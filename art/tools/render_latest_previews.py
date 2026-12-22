"""Render crisp 3D Blender previews of all latest mod additions (Workbenches, 16-Color Launchers + Loaded Bey, 5 New Beys, 128px Stadium)."""

from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import Any

import bpy
from mathutils import Vector

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "art" / "tools"))
from generate_s1_attack_blender import (  # noqa: E402
    ART_BB,
    ART_RENDERS,
    ART_TEX,
    build_contact_sheet,
    build_cube_mesh_from_bb,
    ensure_node_tree,
    import_bbmodel_tree,
    load_bbmodel_from_paths,
    make_mc_stone_floor_texture,
    make_minecraft_material,
    set_bsdf,
    setup_minecraft_stage,
)
from generate_s1_attack_models import ALL_ATTACK_ROSTER, ALL_DEFENSE_ROSTER, ALL_STAMINA_ROSTER, MOD_ASSETS, SYS_DIR  # noqa: E402


def find_outliner_node(nodes: list[Any], name: str) -> dict[str, Any] | None:
    for node in nodes:
        if isinstance(node, dict):
            if node.get("name") == name:
                return node
            found = find_outliner_node(node.get("children", []), name)
            if found is not None:
                return found
    return None


def load_bbmodel_part(
    model_id: str,
    bb_path: Path,
    tex_path: Path,
    bone_name: str,
    loc: tuple[float, float, float] = (0.0, 0.0, 0.0),
    scale: float = 1.0,
) -> bpy.types.Object:
    """Load only a single Beyblade 3D part bone (top_layer, weight_disc, or performance_tip)."""
    bb = json.loads(bb_path.read_text(encoding="utf-8"))
    mat = make_minecraft_material(f"mat_{model_id}_{bone_name}", tex_path, roughness=0.72, metallic=0.14)
    el_by_uuid = {el["uuid"]: el for el in bb["elements"]}
    tex_w, tex_h = bb["resolution"]["width"], bb["resolution"]["height"]
    wrapper = bpy.data.objects.new(f"part_{model_id}_{bone_name}", None)
    wrapper.location = loc
    wrapper.scale = (scale, scale, scale)
    bpy.context.scene.collection.objects.link(wrapper)
    target = find_outliner_node(bb["outliner"], bone_name)
    if target is not None:
        import_bbmodel_tree(target, el_by_uuid, tex_w, tex_h, mat, wrapper)
    return wrapper


def render_3d_parts_previews(floor_tex: Path, showcases: Path) -> None:
    """Render standalone 3D Head / Body / Driver part items and exploded 3D assembly views."""
    spec_by_id = {s["id"]: s for s in ALL_ATTACK_ROSTER}
    parts_dir = ART_RENDERS / "parts"
    parts_dir.mkdir(parents=True, exist_ok=True)

    # A) 3x4 Grid of standalone 3D Part Items: Col 1 = Head (Layer), Col 2 = Body (Disc), Col 3 = Driver (Tip)
    part_showcase_ids = [
        "victory_valkyrie_boost_variable",
        "xeno_xcalibur_magnum_impact",
        "strike_god_valkyrie_6vortex_ultimate_reboot",
        "shadow_amaterios_0_xtreme",
    ]
    part_defs = [
        ("head", "top_layer", -0.17, 1.15, (0.68, -0.82, 0.62), (0.0, 0.0, 0.09)),
        ("body", "weight_disc", -0.10, 1.30, (0.66, -0.80, 0.56), (0.0, 0.0, 0.08)),
        ("driver", "performance_tip", 0.01, 1.95, (0.62, -0.78, 0.36), (0.0, 0.0, 0.14)),
    ]
    grid_paths: list[Path] = []
    for mid in part_showcase_ids:
        era = SYS_DIR[spec_by_id[mid]["system"]]
        bb_path = ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel"
        tex_path = ART_TEX / "beyblades" / f"{mid}.png"
        for short_name, bone_name, z_off, sc, cam_loc, cam_tgt in part_defs:
            bpy.ops.wm.read_factory_settings(use_empty=True)
            scene = bpy.context.scene
            load_bbmodel_part(mid, bb_path, tex_path, bone_name, loc=(0.0, 0.0, z_off * sc), scale=sc)
            setup_minecraft_stage(scene, floor_tex, cam_loc=cam_loc, cam_target=cam_tgt, res=384)
            rpath = parts_dir / f"{mid}_{short_name}_3d_preview.png"
            scene.render.filepath = str(rpath)
            bpy.ops.render.render(write_still=True)
            grid_paths.append(rpath)
    build_contact_sheet(grid_paths, showcases / "parts_head_body_driver_grid.png", cols=3, rows=4, tile=360)

    # B) 2x2 Exploded 3D Assembly View (Head floating above Body floating above Driver!)
    exploded_ids = [
        "victory_valkyrie_boost_variable",
        "lost_longinus_nine_spiral",
        "strike_god_valkyrie_6vortex_ultimate_reboot",
        "cho_z_valkyrie_zenith_evolution",
    ]
    exploded_paths: list[Path] = []
    for mid in exploded_ids:
        era = SYS_DIR[spec_by_id[mid]["system"]]
        bb_path = ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel"
        tex_path = ART_TEX / "beyblades" / f"{mid}.png"
        bpy.ops.wm.read_factory_settings(use_empty=True)
        scene = bpy.context.scene
        load_bbmodel_part(mid, bb_path, tex_path, "performance_tip", loc=(0.0, 0.0, 0.01), scale=1.05)
        load_bbmodel_part(mid, bb_path, tex_path, "weight_disc", loc=(0.0, 0.0, 0.16), scale=1.05)
        load_bbmodel_part(mid, bb_path, tex_path, "top_layer", loc=(0.0, 0.0, 0.34), scale=1.05)
        setup_minecraft_stage(scene, floor_tex, cam_loc=(0.88, -1.08, 0.62), cam_target=(0.0, 0.0, 0.34), res=448)
        rpath = parts_dir / f"{mid}_exploded_preview.png"
        scene.render.filepath = str(rpath)
        bpy.ops.render.render(write_still=True)
        exploded_paths.append(rpath)
    build_contact_sheet(exploded_paths, showcases / "parts_exploded_showcase.png", cols=2, rows=2, tile=448)
    print("ALL 3D PARTS SHOWCASE PREVIEWS RENDERED OK!")


def clear_object_tree(root: bpy.types.Object) -> None:
    """Delete an object, its children, and its mesh/material data blocks cleanly."""
    to_remove: list[bpy.types.Object] = []

    def walk(obj: bpy.types.Object) -> None:
        for ch in list(obj.children):
            walk(ch)
        to_remove.append(obj)

    walk(root)
    meshes = []
    mats = set()
    for obj in to_remove:
        if obj.type == "MESH" and obj.data is not None:
            meshes.append(obj.data)
            for m in obj.data.materials:
                if m is not None:
                    mats.add(m)
        bpy.data.objects.remove(obj, do_unlink=True)
    for msh in meshes:
        if msh.users == 0:
            bpy.data.meshes.remove(msh)
    for mat in mats:
        if mat.users == 0:
            bpy.data.materials.remove(mat)


def render_all_31_parts_catalog(floor_tex: Path, showcases: Path, render_full: bool = False) -> None:
    """Render all 93 standalone 3D parts (and optionally all 31 full Beyblades) and build 4 Attack era catalog sheets."""
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    setup_minecraft_stage(scene, floor_tex, cam_loc=(0.68, -0.82, 0.62), cam_target=(0.0, 0.0, 0.09), res=320)
    cam = scene.camera

    part_defs = [
        ("head", "top_layer", -0.17, 1.15, (0.68, -0.82, 0.62), (0.0, 0.0, 0.09)),
        ("body", "weight_disc", -0.10, 1.30, (0.66, -0.80, 0.56), (0.0, 0.0, 0.08)),
        ("driver", "performance_tip", 0.01, 1.95, (0.62, -0.78, 0.36), (0.0, 0.0, 0.14)),
    ]

    era_order = [
        ("single_layer", "catalog_01_burst_single_layer.png"),
        ("dual_layer", "catalog_02_burst_dual_layer.png"),
        ("god_layer", "catalog_03_evolution_god.png"),
        ("cho_z", "catalog_04_turbo_cho_z.png"),
    ]
    by_sys: dict[str, list[dict[str, Any]]] = {k: [] for k, _ in era_order}
    for spec in ALL_ATTACK_ROSTER:
        by_sys[spec["system"]].append(spec)

    total_parts = 0
    for sys_key, sheet_name in era_order:
        era = SYS_DIR[sys_key]
        era_bey_dir = ART_RENDERS / "beyblades" / era
        era_parts_dir = ART_RENDERS / "parts" / era
        era_bey_dir.mkdir(parents=True, exist_ok=True)
        era_parts_dir.mkdir(parents=True, exist_ok=True)
        row_paths: list[Path] = []
        specs = by_sys[sys_key]

        for spec in specs:
            mid = spec["id"]
            bb_path = ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel"
            tex_path = ART_TEX / "beyblades" / f"{mid}.png"
            full_preview = era_bey_dir / f"{mid}_preview.png"
            if render_full or not full_preview.exists():
                cam.location = Vector((0.76, -0.94, 0.58))
                cam.rotation_euler = (Vector((0.0, 0.0, 0.18)) - cam.location).to_track_quat("-Z", "Y").to_euler()
                full_obj = load_bbmodel_from_paths(mid, bb_path, tex_path)
                scene.render.filepath = str(full_preview)
                bpy.ops.render.render(write_still=True)
                clear_object_tree(full_obj)
            row_paths.append(full_preview)

            for short_name, bone_name, z_off, sc, cam_loc, cam_tgt in part_defs:
                cam.location = Vector(cam_loc)
                cam.rotation_euler = (Vector(cam_tgt) - cam.location).to_track_quat("-Z", "Y").to_euler()
                wrapper = load_bbmodel_part(mid, bb_path, tex_path, bone_name, loc=(0.0, 0.0, z_off * sc), scale=sc)
                rpath = era_parts_dir / f"{mid}_{short_name}_3d_preview.png"
                scene.render.filepath = str(rpath)
                bpy.ops.render.render(write_still=True)
                clear_object_tree(wrapper)
                row_paths.append(rpath)
                total_parts += 1

        build_contact_sheet(row_paths, showcases / sheet_name, cols=4, rows=len(specs), tile=288)
        print(f"BUILT {sheet_name}: {len(specs)} Beyblades ({len(row_paths)} tiles)")

    print(f"ALL 31 BEYBLADES ({total_parts} 3D PARTS) RENDERED & CATALOGED OK!")


def render_all_24_defense_catalog(floor_tex: Path, showcases: Path) -> None:
    """Render all 24 Defense Beyblades (full 3D + all 72 Head/Body/Driver 3D parts) and build 4 Defense era sheets."""
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    setup_minecraft_stage(scene, floor_tex, cam_loc=(0.76, -0.94, 0.58), cam_target=(0.0, 0.0, 0.18), res=320)
    cam = scene.camera

    part_defs = [
        ("head", "top_layer", -0.17, 1.15, (0.68, -0.82, 0.62), (0.0, 0.0, 0.09)),
        ("body", "weight_disc", -0.10, 1.30, (0.66, -0.80, 0.56), (0.0, 0.0, 0.08)),
        ("driver", "performance_tip", 0.01, 1.95, (0.62, -0.78, 0.36), (0.0, 0.0, 0.14)),
    ]
    era_order = [
        ("single_layer", "catalog_05_defense_burst_single.png"),
        ("dual_layer", "catalog_06_defense_burst_dual.png"),
        ("god_layer", "catalog_07_defense_evolution_god.png"),
        ("cho_z", "catalog_08_defense_turbo_cho_z.png"),
    ]
    by_sys: dict[str, list[dict[str, Any]]] = {k: [] for k, _ in era_order}
    for spec in ALL_DEFENSE_ROSTER:
        by_sys[spec["system"]].append(spec)

    total_views = 0
    for sys_key, sheet_name in era_order:
        era = SYS_DIR[sys_key]
        era_bey_dir = ART_RENDERS / "beyblades" / era
        era_parts_dir = ART_RENDERS / "parts" / era
        era_bey_dir.mkdir(parents=True, exist_ok=True)
        era_parts_dir.mkdir(parents=True, exist_ok=True)
        row_paths: list[Path] = []
        specs = by_sys[sys_key]

        for spec in specs:
            mid = spec["id"]
            bb_path = ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel"
            tex_path = ART_TEX / "beyblades" / f"{mid}.png"

            # 1) Full 3D Defense Beyblade preview
            cam.location = Vector((0.76, -0.94, 0.58))
            cam.rotation_euler = (Vector((0.0, 0.0, 0.18)) - cam.location).to_track_quat("-Z", "Y").to_euler()
            full_obj = load_bbmodel_from_paths(mid, bb_path, tex_path)
            full_path = era_bey_dir / f"{mid}_preview.png"
            scene.render.filepath = str(full_path)
            bpy.ops.render.render(write_still=True)
            clear_object_tree(full_obj)
            row_paths.append(full_path)
            total_views += 1

            # 2) Standalone 3D Head / Body / Driver parts
            for short_name, bone_name, z_off, sc, cam_loc, cam_tgt in part_defs:
                cam.location = Vector(cam_loc)
                cam.rotation_euler = (Vector(cam_tgt) - cam.location).to_track_quat("-Z", "Y").to_euler()
                wrapper = load_bbmodel_part(mid, bb_path, tex_path, bone_name, loc=(0.0, 0.0, z_off * sc), scale=sc)
                rpath = era_parts_dir / f"{mid}_{short_name}_3d_preview.png"
                scene.render.filepath = str(rpath)
                bpy.ops.render.render(write_still=True)
                clear_object_tree(wrapper)
                row_paths.append(rpath)
                total_views += 1

        build_contact_sheet(row_paths, showcases / sheet_name, cols=4, rows=len(specs), tile=288)
        print(f"BUILT {sheet_name}: {len(specs)} Defense Beyblades ({len(row_paths)} tiles)")

    print(f"ALL {len(ALL_DEFENSE_ROSTER)} DEFENSE BEYBLADES ({total_views} 3D VIEWS) RENDERED & CATALOGED OK!")


def render_all_stamina_catalog(floor_tex: Path, showcases: Path) -> None:
    """Render all 24 Stamina Beyblades (full 3D + all 72 Head/Body/Driver 3D parts) and build 4 Stamina era sheets."""
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    setup_minecraft_stage(scene, floor_tex, cam_loc=(0.76, -0.94, 0.58), cam_target=(0.0, 0.0, 0.18), res=320)
    cam = scene.camera

    part_defs = [
        ("head", "top_layer", -0.17, 1.15, (0.68, -0.82, 0.62), (0.0, 0.0, 0.09)),
        ("body", "weight_disc", -0.10, 1.30, (0.66, -0.80, 0.56), (0.0, 0.0, 0.08)),
        ("driver", "performance_tip", 0.01, 1.95, (0.62, -0.78, 0.36), (0.0, 0.0, 0.14)),
    ]
    era_order = [
        ("single_layer", "catalog_09_stamina_burst_single.png"),
        ("dual_layer", "catalog_10_stamina_burst_dual.png"),
        ("god_layer", "catalog_11_stamina_evolution_god.png"),
        ("cho_z", "catalog_12_stamina_turbo_cho_z.png"),
    ]
    by_sys: dict[str, list[dict[str, Any]]] = {k: [] for k, _ in era_order}
    for spec in ALL_STAMINA_ROSTER:
        by_sys[spec["system"]].append(spec)

    total_views = 0
    for sys_key, sheet_name in era_order:
        era = SYS_DIR[sys_key]
        era_bey_dir = ART_RENDERS / "beyblades" / era
        era_parts_dir = ART_RENDERS / "parts" / era
        era_bey_dir.mkdir(parents=True, exist_ok=True)
        era_parts_dir.mkdir(parents=True, exist_ok=True)
        row_paths: list[Path] = []
        specs = by_sys[sys_key]

        for spec in specs:
            mid = spec["id"]
            bb_path = ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel"
            tex_path = ART_TEX / "beyblades" / f"{mid}.png"

            cam.location = Vector((0.76, -0.94, 0.58))
            cam.rotation_euler = (Vector((0.0, 0.0, 0.18)) - cam.location).to_track_quat("-Z", "Y").to_euler()
            full_obj = load_bbmodel_from_paths(mid, bb_path, tex_path)
            full_path = era_bey_dir / f"{mid}_preview.png"
            scene.render.filepath = str(full_path)
            bpy.ops.render.render(write_still=True)
            clear_object_tree(full_obj)
            row_paths.append(full_path)
            total_views += 1

            for short_name, bone_name, z_off, sc, cam_loc, cam_tgt in part_defs:
                cam.location = Vector(cam_loc)
                cam.rotation_euler = (Vector(cam_tgt) - cam.location).to_track_quat("-Z", "Y").to_euler()
                wrapper = load_bbmodel_part(mid, bb_path, tex_path, bone_name, loc=(0.0, 0.0, z_off * sc), scale=sc)
                rpath = era_parts_dir / f"{mid}_{short_name}_3d_preview.png"
                scene.render.filepath = str(rpath)
                bpy.ops.render.render(write_still=True)
                clear_object_tree(wrapper)
                row_paths.append(rpath)
                total_views += 1

        build_contact_sheet(row_paths, showcases / sheet_name, cols=4, rows=len(specs), tile=288)
        print(f"BUILT {sheet_name}: {len(specs)} Stamina Beyblades ({len(row_paths)} tiles)")

    print(f"ALL {len(ALL_STAMINA_ROSTER)} STAMINA BEYBLADES ({total_views} 3D VIEWS) RENDERED & CATALOGED OK!")


def load_mc_block_model(
    name: str,
    model_json: Path,
    tex_path: Path,
    loc: tuple[float, float, float] = (0.0, 0.0, 0.0),
    tint_rgb: tuple[float, float, float] | None = None,
) -> bpy.types.Object:
    """Load a Minecraft block/item JSON model into Blender with crisp nearest-neighbor UVs and optional tintindex=0 dye color."""
    data = json.loads(model_json.read_text(encoding="utf-8"))
    root = bpy.data.objects.new(name, None)
    bpy.context.collection.objects.link(root)
    root.location = Vector(loc)

    mat_plain = make_minecraft_material(f"{name}_mat", tex_path, roughness=0.72, metallic=0.14)
    mat_tinted = mat_plain
    if tint_rgb is not None:
        mat_tinted = bpy.data.materials.new(name=f"{name}_tinted_mat")
        nt = ensure_node_tree(mat_tinted)
        bsdf = nt.nodes.get("Principled BSDF")
        tex_node = nt.nodes.new("ShaderNodeTexImage")
        img = bpy.data.images.load(str(tex_path), check_existing=True)
        img.pack()
        tex_node.image = img
        tex_node.interpolation = "Closest"
        mix = nt.nodes.new("ShaderNodeMix")
        mix.data_type = "RGBA"
        mix.blend_type = "MULTIPLY"
        mix.inputs["Factor"].default_value = 1.0
        mix.inputs["B"].default_value = (tint_rgb[0], tint_rgb[1], tint_rgb[2], 1.0)
        nt.links.new(tex_node.outputs["Color"], mix.inputs["A"])
        if bsdf:
            nt.links.new(mix.outputs["Result"], bsdf.inputs["Base Color"])
            set_bsdf(bsdf, "Roughness", 0.65)
            set_bsdf(bsdf, "Metallic", 0.12)

    img_size = 64
    for idx, el in enumerate(data.get("elements", [])):
        fr = [v - 8.0 for v in el["from"]]
        to = [v - 8.0 for v in el["to"]]
        rot_info = el.get("rotation")
        if rot_info:
            orig = [v - 8.0 for v in rot_info["origin"]]
            axis = rot_info["axis"]
            ang = float(rot_info["angle"])
            rot = [ang if axis == "x" else 0.0, ang if axis == "y" else 0.0, ang if axis == "z" else 0.0]
        else:
            orig = [(fr[0] + to[0]) / 2.0, (fr[1] + to[1]) / 2.0, (fr[2] + to[2]) / 2.0]
            rot = [0.0, 0.0, 0.0]

        is_tinted = any(f.get("tintindex") == 0 for f in el["faces"].values())
        faces = {
            fn: {"uv": [u * (img_size / 16.0) for u in f["uv"]]}
            for fn, f in el["faces"].items()
        }
        bb_el = {"name": f"{name}_{idx}", "from": fr, "to": to, "origin": orig, "rotation": rot, "faces": faces}
        build_cube_mesh_from_bb(bb_el, img_size, img_size, mat_tinted if is_tinted else mat_plain, root)
    return root


def render_remodel_hero_showcase(floor_tex: Path, showcases: Path) -> None:
    """Render a crisp 4x3 high-res close-up hero sheet of iconic V2 remodeled Attack, Defense & Stamina Beyblades."""
    hero_ids = [
        "cho_z_valkyrie_zenith_evolution",
        "buster_xcalibur_1dash_sword",
        "bloody_longinus_13_jolt",
        "killer_deathscyther_2vortex_hunter",
        "kreis_satan_2glaive_loop",
        "orb_egis_outer_quest",
        "perfect_phoenix_0_atomic",
        "emperor_forneus_0_yard",
        "drain_fafnir_8_nothing",
        "geist_fafnir_8dash_absorb",
        "archer_hercules_13_eternal",
        "maximum_garuda_8flow_flugel",
    ]
    spec_by_id = {s["id"]: s for s in ALL_ATTACK_ROSTER + ALL_DEFENSE_ROSTER + ALL_STAMINA_ROSTER}
    hero_dir = ART_RENDERS / "hero_remodel"
    hero_dir.mkdir(parents=True, exist_ok=True)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    setup_minecraft_stage(scene, floor_tex, cam_loc=(0.76, -0.92, 0.72), cam_target=(0.0, 0.0, 0.21), res=448)
    paths: list[Path] = []
    for mid in hero_ids:
        era = SYS_DIR[spec_by_id[mid]["system"]]
        obj = load_bbmodel_from_paths(mid, ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel", ART_TEX / "beyblades" / f"{mid}.png")
        rpath = hero_dir / f"{mid}_hero.png"
        scene.render.filepath = str(rpath)
        bpy.ops.render.render(write_still=True)
        clear_object_tree(obj)
        paths.append(rpath)
    build_contact_sheet(paths, showcases / "remodel_hero_showcase.png", cols=4, rows=3, tile=420)
    print("BUILT remodel_hero_showcase.png (4x3 V2 Attack/Defense/Stamina) OK!")


def main() -> None:
    floor_tex = make_mc_stone_floor_texture(ART_TEX / "_ref" / "_mc_stadium_floor_ref.png")
    showcases = ART_RENDERS / "showcases"
    showcases.mkdir(parents=True, exist_ok=True)
    wb_renders = ART_RENDERS / "workbenches"
    wb_renders.mkdir(parents=True, exist_ok=True)

    if "--all-latest" in sys.argv:
        render_remodel_hero_showcase(floor_tex, showcases)
        render_all_31_parts_catalog(floor_tex, showcases, render_full=True)
        render_all_24_defense_catalog(floor_tex, showcases)
        render_all_stamina_catalog(floor_tex, showcases)
        render_3d_parts_previews(floor_tex, showcases)
        return

    if "--stamina-catalog" in sys.argv:
        render_all_stamina_catalog(floor_tex, showcases)
        return

    if "--hero-only" in sys.argv:
        render_remodel_hero_showcase(floor_tex, showcases)
        return

    if "--remodel-attack" in sys.argv:
        render_remodel_hero_showcase(floor_tex, showcases)
        render_all_31_parts_catalog(floor_tex, showcases, render_full=True)
        return

    if "--defense-catalog" in sys.argv:
        render_all_24_defense_catalog(floor_tex, showcases)
        return

    if "--all-parts" in sys.argv:
        render_all_31_parts_catalog(floor_tex, showcases)
        return

    if "--parts-only" in sys.argv:
        render_3d_parts_previews(floor_tex, showcases)
        return

    # 1. Render the 5 New Attack Beyblades + Cho-Z Valkyrie showcase (3x2 contact sheet)
    new_ids = [
        "amaterios_aero_assault",
        "fang_fenrir_boost_jaggy",
        "shining_amaterios_3_destroy",
        "duo_eclipse_12meteor_sword",
        "shadow_amaterios_0_xtreme",
        "cho_z_valkyrie_zenith_evolution",
    ]
    spec_by_id = {s["id"]: s for s in ALL_ATTACK_ROSTER}
    new_paths: list[Path] = []
    for mid in new_ids:
        era = SYS_DIR[spec_by_id[mid]["system"]]
        bpy.ops.wm.read_factory_settings(use_empty=True)
        scene = bpy.context.scene
        load_bbmodel_from_paths(mid, ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel", ART_TEX / "beyblades" / f"{mid}.png")
        setup_minecraft_stage(scene, floor_tex, res=448)
        rdir = ART_RENDERS / "beyblades" / era
        rdir.mkdir(parents=True, exist_ok=True)
        rpath = rdir / f"{mid}_preview.png"
        scene.render.filepath = str(rpath)
        bpy.ops.render.render(write_still=True)
        new_paths.append(rpath)
    build_contact_sheet(new_paths, showcases / "new_5_attack_beyblades.png", cols=3, rows=2, tile=384)

    # 2. Render 1x2 Beyblade Workbench + 1x1 Bey Launcher Workbench side-by-side showcase!
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    wb_tex = MOD_ASSETS / "textures" / "block" / "beyblade_workbench.png"
    load_mc_block_model("wb_left", MOD_ASSETS / "models" / "block" / "beyblade_workbench_left.json", wb_tex, loc=(-0.5, 0.0, 0.0))
    load_mc_block_model("wb_right", MOD_ASSETS / "models" / "block" / "beyblade_workbench_right.json", wb_tex, loc=(0.5, 0.0, 0.0))
    setup_minecraft_stage(scene, floor_tex, cam_loc=(1.65, -2.65, 1.85), cam_target=(0.0, 0.0, 0.65), res=640)
    wb_1x2_path = wb_renders / "beyblade_workbench_1x2_preview.png"
    scene.render.filepath = str(wb_1x2_path)
    bpy.ops.render.render(write_still=True)

    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    load_mc_block_model("launcher_wb", MOD_ASSETS / "models" / "block" / "bey_launcher_workbench.json", wb_tex, loc=(0.0, 0.0, 0.0))
    setup_minecraft_stage(scene, floor_tex, cam_loc=(1.35, -1.95, 1.55), cam_target=(0.0, 0.0, 0.62), res=640)
    lwb_path = wb_renders / "bey_launcher_workbench_preview.png"
    scene.render.filepath = str(lwb_path)
    bpy.ops.render.render(write_still=True)
    build_contact_sheet([wb_1x2_path, lwb_path], showcases / "workbenches_showcase.png", cols=2, rows=1, tile=512)

    # 3. Render 16-Color Dyeable Launchers (White-Front & Outside-Grip) + Loaded 3D Victory Valkyrie on prongs!
    dye_samples = [
        ("red_dyed_logger", "custom_logger_launcher", (0.85, 0.14, 0.18), True),
        ("cyan_dyed_logger", "custom_logger_launcher", (0.09, 0.68, 0.78), False),
        ("lime_dyed_logger", "custom_logger_launcher", (0.45, 0.85, 0.14), False),
        ("blue_dyed_sword", "sword_launcher", (0.14, 0.36, 0.88), True),
    ]
    dye_paths: list[Path] = []
    (ART_RENDERS / "launchers").mkdir(parents=True, exist_ok=True)
    for out_name, lid, rgb, load_bey in dye_samples:
        bpy.ops.wm.read_factory_settings(use_empty=True)
        scene = bpy.context.scene
        load_mc_block_model(
            out_name,
            MOD_ASSETS / "models" / "item" / f"{lid}.json",
            MOD_ASSETS / "textures" / "item" / f"{lid}.png",
            loc=(0.0, 0.0, 0.35),
            tint_rgb=rgb,
        )
        if load_bey:
            bey_z = 0.25 if lid == "sword_launcher" else 0.17
            load_bbmodel_from_paths(
                "victory_valkyrie_boost_variable",
                ART_BB / "beyblades" / "burst_dual_layer" / "victory_valkyrie_boost_variable" / "victory_valkyrie_boost_variable.bbmodel",
                ART_TEX / "beyblades" / "victory_valkyrie_boost_variable.png",
                loc=(0.0, 0.05, bey_z),
                rot_z_deg=20.0,
            )
        if lid == "sword_launcher":
            cam_loc, cam_tgt = (1.65, -1.85, 1.25), (0.0, 0.0, 0.65)
        else:
            cam_loc, cam_tgt = (1.35, -2.35, 1.55), (0.35, 0.0, 0.62)
        setup_minecraft_stage(scene, floor_tex, cam_loc=cam_loc, cam_target=cam_tgt, res=512)
        rpath = ART_RENDERS / "launchers" / f"{out_name}_preview.png"
        scene.render.filepath = str(rpath)
        bpy.ops.render.render(write_still=True)
        dye_paths.append(rpath)
    build_contact_sheet(dye_paths, showcases / "dyed_launchers_and_loaded_bey.png", cols=2, rows=2, tile=448)

    # 4. Re-render crisp 128x128 Anime WBBA Tournament Stadium Battle Diorama!
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    load_bbmodel_from_paths(
        "wbba_beystadium",
        ART_BB / "stadium" / "wbba_beystadium" / "wbba_beystadium.bbmodel",
        ART_TEX / "stadium" / "wbba_beystadium.png",
        stadium_glow=True,
    )
    load_bbmodel_from_paths(
        "cho_z_valkyrie_zenith_evolution",
        ART_BB / "beyblades" / "turbo_cho_z" / "cho_z_valkyrie_zenith_evolution" / "cho_z_valkyrie_zenith_evolution.bbmodel",
        ART_TEX / "beyblades" / "cho_z_valkyrie_zenith_evolution.png",
        loc=(-0.50, 0.18, 0.09),
        rot_z_deg=25.0,
    )
    load_bbmodel_from_paths(
        "shadow_amaterios_0_xtreme",
        ART_BB / "beyblades" / "turbo_cho_z" / "shadow_amaterios_0_xtreme" / "shadow_amaterios_0_xtreme.bbmodel",
        ART_TEX / "beyblades" / "shadow_amaterios_0_xtreme.png",
        loc=(0.50, -0.18, 0.09),
        rot_z_deg=-35.0,
    )
    setup_minecraft_stage(scene, floor_tex, cam_loc=(0.0, -4.25, 2.85), cam_target=(0.0, 0.0, 0.14), res=800)
    scene.render.filepath = str(showcases / "wbba_stadium_128px_preview.png")
    bpy.ops.render.render(write_still=True)
    print("ALL 4 LATEST SHOWCASE PREVIEWS RENDERED OK!")


if __name__ == "__main__":
    main()
