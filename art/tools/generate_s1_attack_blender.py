"""Build Minecraft-native voxel Blender scenes & renders using the organized art/ folder hierarchy.

Run inside Blender headless:
  blender --background --python-exit-code 1 --python art/tools/generate_s1_attack_blender.py
  Optional flags: --stadium-only | --launchers-only
"""

from __future__ import annotations

import json
import math
import sys
from pathlib import Path
from typing import Any

import bmesh
import bpy
from mathutils import Euler, Vector

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "art" / "tools"))
from generate_s1_attack_models import ALL_ATTACK_ROSTER, SYS_DIR, encode_png, pixel_hash  # noqa: E402

ART_BB = ROOT / "art" / "blockbench"
ART_TEX = ROOT / "art" / "textures"
ART_BLENDER = ROOT / "art" / "blender"
ART_RENDERS = ROOT / "art" / "renders"

MC_UNIT = 1.0 / 16.0


def ensure_node_tree(datablock: Any) -> Any:
    if getattr(datablock, "node_tree", None) is None and hasattr(datablock, "use_nodes"):
        datablock.use_nodes = True
    return datablock.node_tree


def set_bsdf(bsdf: Any, name: str, value: Any, fallbacks: tuple[str, ...] = ()) -> None:
    for key in (name, *fallbacks):
        if key in bsdf.inputs:
            bsdf.inputs[key].default_value = value
            return


def bb_to_bl(x: float, y: float, z: float) -> Vector:
    return Vector((x * MC_UNIT, -z * MC_UNIT, y * MC_UNIT))


def make_minecraft_material(
    name: str,
    tex_path: Path,
    roughness: float = 0.78,
    metallic: float = 0.06,
    use_alpha: bool = False,
    emission_strength: float = 0.0,
) -> bpy.types.Material:
    mat = bpy.data.materials.new(name=name)
    nt = ensure_node_tree(mat)
    bsdf = nt.nodes.get("Principled BSDF")
    tex_node = nt.nodes.new("ShaderNodeTexImage")
    img = bpy.data.images.load(str(tex_path), check_existing=True)
    img.pack()
    tex_node.image = img
    tex_node.interpolation = "Closest"
    if bsdf:
        nt.links.new(tex_node.outputs["Color"], bsdf.inputs["Base Color"])
        if use_alpha and "Alpha" in bsdf.inputs:
            nt.links.new(tex_node.outputs["Alpha"], bsdf.inputs["Alpha"])
        if emission_strength > 0.0:
            for ekey in ("Emission Color", "Emission"):
                if ekey in bsdf.inputs:
                    nt.links.new(tex_node.outputs["Color"], bsdf.inputs[ekey])
                    break
            set_bsdf(bsdf, "Emission Strength", emission_strength)
        set_bsdf(bsdf, "Roughness", roughness)
        set_bsdf(bsdf, "Metallic", metallic)
        set_bsdf(bsdf, "Specular IOR Level", 0.22, ("Specular",))
        set_bsdf(bsdf, "Coat Weight", 0.0, ("Clearcoat",))
    if use_alpha and hasattr(mat, "blend_method"):
        try:
            mat.blend_method = "BLEND"
        except Exception:
            pass
    return mat


def make_mc_stone_floor_texture(out_path: Path) -> Path:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    base_shades = [(132, 136, 142, 255), (124, 128, 134, 255), (114, 118, 124, 255), (142, 146, 152, 255)]
    border_hi = (154, 158, 164, 255)
    border_lo = (96, 100, 108, 255)
    grid = [[(0, 0, 0, 255) for _ in range(16)] for _ in range(16)]
    for y in range(16):
        for x in range(16):
            if x == 0 or y == 0:
                grid[y][x] = border_hi
            elif x == 15 or y == 15:
                grid[y][x] = border_lo
            else:
                grid[y][x] = base_shades[pixel_hash(x, y, 42) % len(base_shades)]
    out_path.write_bytes(encode_png(16, 16, grid))
    return out_path


def build_cube_mesh_from_bb(el: dict[str, Any], tex_w: int, tex_h: int, mat: bpy.types.Material, parent: bpy.types.Object) -> bpy.types.Object:
    fx, fy, fz = el["from"]
    tx, ty, tz = el["to"]
    ox, oy, oz = el["origin"]
    rx, ry, rz = el.get("rotation", [0.0, 0.0, 0.0])

    rot_bb = Euler((math.radians(rx), math.radians(ry), math.radians(rz)), "XYZ").to_matrix().to_4x4()
    orig_bb = Vector((ox, oy, oz))

    def pt(x: float, y: float, z: float) -> Vector:
        p = orig_bb + (rot_bb @ (Vector((x, y, z)) - orig_bb))
        return bb_to_bl(p.x, p.y, p.z)

    bm = bmesh.new()
    uv_layer = bm.loops.layers.uv.new("UVMap")

    v000 = bm.verts.new(pt(fx, fy, fz))
    v100 = bm.verts.new(pt(tx, fy, fz))
    v110 = bm.verts.new(pt(tx, ty, fz))
    v010 = bm.verts.new(pt(fx, ty, fz))
    v001 = bm.verts.new(pt(fx, fy, tz))
    v101 = bm.verts.new(pt(tx, fy, tz))
    v111 = bm.verts.new(pt(tx, ty, tz))
    v011 = bm.verts.new(pt(fx, ty, tz))

    face_defs = [
        ("north", (v100, v000, v010, v110)),
        ("south", (v001, v101, v111, v011)),
        ("west",  (v000, v001, v011, v010)),
        ("east",  (v101, v100, v110, v111)),
        ("up",    (v011, v111, v110, v010)),
        ("down",  (v000, v100, v101, v001)),
    ]

    faces_data = el["faces"]
    for fname, verts in face_defs:
        face = bm.faces.new(verts)
        face.smooth = False
        u1, v1, u2, v2 = faces_data[fname]["uv"]
        nu1, nu2 = u1 / tex_w, u2 / tex_w
        nv_top = 1.0 - (v1 / tex_h)
        nv_bot = 1.0 - (v2 / tex_h)
        for loop, uv in zip(face.loops, [(nu1, nv_bot), (nu2, nv_bot), (nu2, nv_top), (nu1, nv_top)]):
            loop[uv_layer].uv = uv

    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    mesh = bpy.data.meshes.new(el["name"])
    bm.to_mesh(mesh)
    bm.free()

    obj = bpy.data.objects.new(el["name"], mesh)
    obj.data.materials.append(mat)
    bpy.context.scene.collection.objects.link(obj)
    obj.parent = parent
    return obj


def import_bbmodel_tree(
    node: dict[str, Any],
    el_by_uuid: dict[str, dict[str, Any]],
    tex_w: int,
    tex_h: int,
    mat: bpy.types.Material,
    parent: bpy.types.Object | None,
    glow_mat: bpy.types.Material | None = None,
) -> bpy.types.Object:
    grp = bpy.data.objects.new(node["name"], None)
    bpy.context.scene.collection.objects.link(grp)
    if parent is not None:
        grp.parent = parent
    grp["bb_pivot"] = node.get("origin", [0.0, 0.0, 0.0])
    for child in node.get("children", []):
        if isinstance(child, str):
            el = el_by_uuid[child]
            use_mat = glow_mat if (glow_mat is not None and any(k in el["name"] for k in ("amber", "green_led"))) else mat
            build_cube_mesh_from_bb(el, tex_w, tex_h, use_mat, grp)
        elif isinstance(child, dict):
            import_bbmodel_tree(child, el_by_uuid, tex_w, tex_h, mat, grp, glow_mat=glow_mat)
    return grp


def load_bbmodel_from_paths(
    model_id: str,
    bb_path: Path,
    tex_path: Path,
    use_alpha: bool = False,
    loc: tuple[float, float, float] = (0, 0, 0),
    rot_z_deg: float = 0.0,
    stadium_glow: bool = False,
) -> bpy.types.Object:
    bb = json.loads(bb_path.read_text(encoding="utf-8"))
    mat = make_minecraft_material(f"mat_{model_id}", tex_path, roughness=0.76, metallic=0.06, use_alpha=use_alpha)
    glow_mat = make_minecraft_material(f"mat_{model_id}_glow", tex_path, roughness=0.35, metallic=0.0, emission_strength=1.45) if stadium_glow else None
    el_by_uuid = {el["uuid"]: el for el in bb["elements"]}
    tex_w, tex_h = bb["resolution"]["width"], bb["resolution"]["height"]
    wrapper = bpy.data.objects.new(f"asset_{model_id}", None)
    wrapper.location = loc
    wrapper.rotation_euler = Euler((0.0, 0.0, math.radians(rot_z_deg)), "XYZ")
    bpy.context.scene.collection.objects.link(wrapper)
    for root_node in bb["outliner"]:
        import_bbmodel_tree(root_node, el_by_uuid, tex_w, tex_h, mat, wrapper, glow_mat=glow_mat)
    return wrapper


def setup_minecraft_stage(
    scene: bpy.types.Scene,
    floor_tex: Path,
    cam_loc: tuple[float, float, float] = (0.76, -0.94, 0.58),
    cam_target: tuple[float, float, float] = (0.0, 0.0, 0.18),
    res: int = 512,
) -> None:
    bm = bmesh.new()
    uv_layer = bm.loops.layers.uv.new("UVMap")
    size = 8.0
    f = bm.faces.new((
        bm.verts.new((-size, -size, 0.0)),
        bm.verts.new((size, -size, 0.0)),
        bm.verts.new((size, size, 0.0)),
        bm.verts.new((-size, size, 0.0)),
    ))
    f.smooth = False
    tiles = size * 2.0
    for loop, uv in zip(f.loops, [(0, 0), (tiles, 0), (tiles, tiles), (0, tiles)]):
        loop[uv_layer].uv = uv
    mesh = bpy.data.meshes.new("mc_stadium_floor")
    bm.to_mesh(mesh)
    bm.free()

    floor = bpy.data.objects.new("mc_stadium_floor", mesh)
    floor.location = (0.0, 0.0, -0.002)
    floor.data.materials.append(make_minecraft_material("mat_mc_stone_floor", floor_tex, roughness=0.92, metallic=0.0))
    bpy.context.scene.collection.objects.link(floor)

    world = bpy.data.worlds.new("MinecraftDaySky")
    scene.world = world
    nt = ensure_node_tree(world)
    bg = nt.nodes.get("Background") if nt else None
    if bg:
        bg.inputs["Color"].default_value = (0.48, 0.66, 0.92, 1.0)
        bg.inputs["Strength"].default_value = 0.78

    sun_data = bpy.data.lights.new("MinecraftSun", type="SUN")
    sun_data.energy = 3.1
    sun_data.angle = math.radians(4.0)
    sun_data.color = (1.0, 0.98, 0.92)
    sun = bpy.data.objects.new("MinecraftSun", sun_data)
    sun.rotation_euler = Euler((math.radians(48), math.radians(15), math.radians(38)), "XYZ")
    bpy.context.scene.collection.objects.link(sun)

    fill_data = bpy.data.lights.new("SkyFill", type="SUN")
    fill_data.energy = 0.9
    fill_data.angle = math.radians(25.0)
    fill_data.color = (0.78, 0.88, 1.0)
    fill = bpy.data.objects.new("SkyFill", fill_data)
    fill.rotation_euler = Euler((math.radians(60), 0.0, math.radians(-135)), "XYZ")
    bpy.context.scene.collection.objects.link(fill)

    cam_data = bpy.data.cameras.new("MinecraftCamera")
    cam_data.lens = 50
    cam = bpy.data.objects.new("MinecraftCamera", cam_data)
    cam.location = cam_loc
    direction = Vector(cam_target) - cam.location
    cam.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()
    bpy.context.scene.collection.objects.link(cam)
    scene.camera = cam

    avail = {item.identifier for item in scene.render.bl_rna.properties["engine"].enum_items}
    if "BLENDER_EEVEE_NEXT" in avail:
        scene.render.engine = "BLENDER_EEVEE_NEXT"
    elif "BLENDER_EEVEE" in avail:
        scene.render.engine = "BLENDER_EEVEE"
    else:
        scene.render.engine = "CYCLES"
        scene.cycles.samples = 32

    scene.render.resolution_x = res
    scene.render.resolution_y = res
    scene.render.resolution_percentage = 100
    scene.render.image_settings.file_format = "PNG"
    vt = {i.identifier for i in scene.view_settings.bl_rna.properties["view_transform"].enum_items}
    scene.view_settings.view_transform = "Standard" if "Standard" in vt else "AgX"


def build_contact_sheet(render_paths: list[Path], out_path: Path, cols: int, rows: int, tile: int = 256) -> None:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    width, height = cols * tile, rows * tile
    sheet = bpy.data.images.new(out_path.stem, width=width, height=height, alpha=True)
    buf = [0.08, 0.10, 0.13, 1.0] * (width * height)

    for idx, rpath in enumerate(render_paths[: cols * rows]):
        img = bpy.data.images.load(str(rpath))
        img.scale(tile, tile)
        px = list(img.pixels)
        col = idx % cols
        row = (rows - 1) - (idx // cols)
        for y in range(tile):
            src_off = y * tile * 4
            dst_off = ((row * tile + y) * width + col * tile) * 4
            buf[dst_off : dst_off + tile * 4] = px[src_off : src_off + tile * 4]
        bpy.data.images.remove(img)

    sheet.pixels[:] = buf
    sheet.filepath_raw = str(out_path)
    sheet.file_format = "PNG"
    sheet.save()
    bpy.data.images.remove(sheet)


def main() -> None:
    floor_tex = make_mc_stone_floor_texture(ART_TEX / "_ref" / "_mc_stadium_floor_ref.png")
    stadium_only = "--stadium-only" in sys.argv
    launchers_only = "--launchers-only" in sys.argv
    showcases = ART_RENDERS / "showcases"
    showcases.mkdir(parents=True, exist_ok=True)

    # 1. Beyblades (unless skipped)
    if not stadium_only and not launchers_only:
        render_paths: list[Path] = []
        evo_turbo_paths: list[Path] = []
        by_id: dict[str, Path] = {}
        for spec in ALL_ATTACK_ROSTER:
            mid = spec["id"]
            era = SYS_DIR[spec["system"]]
            bpy.ops.wm.read_factory_settings(use_empty=True)
            scene = bpy.context.scene
            load_bbmodel_from_paths(mid, ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel", ART_TEX / "beyblades" / f"{mid}.png")
            setup_minecraft_stage(scene, floor_tex)

            bdir = ART_BLENDER / "beyblades" / era / mid
            bdir.mkdir(parents=True, exist_ok=True)
            bpy.ops.wm.save_as_mainfile(filepath=str(bdir / f"{mid}.blend"))

            rdir = ART_RENDERS / "beyblades" / era
            rdir.mkdir(parents=True, exist_ok=True)
            rpath = rdir / f"{mid}_preview.png"
            scene.render.filepath = str(rpath)
            bpy.ops.render.render(write_still=True)
            render_paths.append(rpath)
            by_id[mid] = rpath
            if spec["system"] in ("god_layer", "cho_z"):
                evo_turbo_paths.append(rpath)

        build_contact_sheet(render_paths[:12], showcases / "s1_attack_showcase.png", cols=4, rows=3, tile=320)
        build_contact_sheet(evo_turbo_paths, showcases / "evo_turbo_attack_showcase.png", cols=4, rows=4, tile=288)
        build_contact_sheet(render_paths, showcases / "all_attack_showcase.png", cols=6, rows=5, tile=224)
        hero_ids = [
            "valkyrie_wing_accel", "victory_valkyrie_boost_variable", "xeno_xcalibur_magnum_impact", "lost_longinus_nine_spiral",
            "god_valkyrie_6vortex_reboot", "nightmare_longinus_destroy", "buster_xcalibur_1dash_sword", "cho_z_valkyrie_zenith_evolution",
        ]
        build_contact_sheet([by_id[h] for h in hero_ids], showcases / "hero_anime_comparison.png", cols=4, rows=2, tile=448)

    # 2. Launchers (unless stadium-only)
    if not stadium_only:
        launcher_ids = ["dark_logger_launcher", "gold_logger_launcher", "blue_logger_launcher", "purple_logger_launcher", "sword_launcher"]
        launcher_paths: list[Path] = []
        (ART_RENDERS / "launchers").mkdir(parents=True, exist_ok=True)
        for lid in launcher_ids:
            bpy.ops.wm.read_factory_settings(use_empty=True)
            scene = bpy.context.scene
            load_bbmodel_from_paths(lid, ART_BB / "launchers" / lid / f"{lid}.bbmodel", ART_TEX / "launchers" / f"{lid}.png")
            if lid == "sword_launcher":
                cam_loc, cam_tgt = (1.55, -1.75, 1.15), (0.05, 0.0, 0.42)
            else:
                cam_loc, cam_tgt = (-0.95, -2.15, 1.45), (-0.20, -0.05, 0.40)
            setup_minecraft_stage(scene, floor_tex, cam_loc=cam_loc, cam_target=cam_tgt, res=512)
            ldir = ART_BLENDER / "launchers" / lid
            ldir.mkdir(parents=True, exist_ok=True)
            bpy.ops.wm.save_as_mainfile(filepath=str(ldir / f"{lid}.blend"))
            rpath = ART_RENDERS / "launchers" / f"{lid}_preview.png"
            scene.render.filepath = str(rpath)
            bpy.ops.render.render(write_still=True)
            launcher_paths.append(rpath)
        build_contact_sheet(launcher_paths[:4], showcases / "launchers_showcase.png", cols=2, rows=2, tile=448)
        if launchers_only:
            return

    # 3. Anime Charcoal & Neon WBBA Tournament Beystadium + Battle Showcase!
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    load_bbmodel_from_paths(
        "wbba_beystadium",
        ART_BB / "stadium" / "wbba_beystadium" / "wbba_beystadium.bbmodel",
        ART_TEX / "stadium" / "wbba_beystadium.png",
        stadium_glow=True,
    )
    # Match the iconic front-elevated anime viewing angle!
    setup_minecraft_stage(scene, floor_tex, cam_loc=(0.0, -4.25, 2.85), cam_target=(0.0, 0.0, 0.14), res=800)

    sdir = ART_BLENDER / "stadium" / "wbba_beystadium"
    sdir.mkdir(parents=True, exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=str(sdir / "wbba_beystadium.blend"))

    (ART_RENDERS / "stadium").mkdir(parents=True, exist_ok=True)
    scene.render.filepath = str(ART_RENDERS / "stadium" / "wbba_beystadium_preview.png")
    bpy.ops.render.render(write_still=True)

    # Battle Diorama: Victory Valkyrie vs Lost Longinus clashing over the neon blue crosshairs & red ring!
    load_bbmodel_from_paths(
        "victory_valkyrie_boost_variable",
        ART_BB / "beyblades" / "burst_dual_layer" / "victory_valkyrie_boost_variable" / "victory_valkyrie_boost_variable.bbmodel",
        ART_TEX / "beyblades" / "victory_valkyrie_boost_variable.png",
        loc=(-0.45, 0.15, 0.08),
        rot_z_deg=25.0,
    )
    load_bbmodel_from_paths(
        "lost_longinus_nine_spiral",
        ART_BB / "beyblades" / "burst_dual_layer" / "lost_longinus_nine_spiral" / "lost_longinus_nine_spiral.bbmodel",
        ART_TEX / "beyblades" / "lost_longinus_nine_spiral.png",
        loc=(0.45, -0.15, 0.08),
        rot_z_deg=-40.0,
    )
    scene.render.filepath = str(showcases / "wbba_stadium_battle.png")
    bpy.ops.render.render(write_still=True)
    print("RENDERED ANIME BLACK & NEON WBBA BEYSTADIUM + BATTLE DIORAMA!")


if __name__ == "__main__":
    main()
