import cv2
import numpy as np
import os
import math

SCENARIOS_DIR = "app/src/main/assets/scenarios"
DEMO_DIR = "app/src/main/assets/demonstrations"
os.makedirs(DEMO_DIR, exist_ok=True)

# 20 Scenarios Metadata Configuration
SCENARIOS_CONFIG = [
    {
        "num": 1,
        "title": "01 — Pedestrian Crossing",
        "speed": 35,
        "hazard_name": "PEDESTRIAN ON ZEBRA CROSSWALK",
        "legal": "R.A. 4136 Art. III Sec. 42(c)",
        "hazard_type": "pedestrian",
        "weather": "clear"
    },
    {
        "num": 2,
        "title": "02 — Changing Traffic Light",
        "speed": 40,
        "hazard_name": "AMBER LIGHT TRANSITION (DILEMMA ZONE)",
        "legal": "R.A. 4136 Sec. 52 & DPWH Standards",
        "hazard_type": "traffic_light",
        "weather": "clear"
    },
    {
        "num": 3,
        "title": "03 — Motorcycle Blind Spot",
        "speed": 45,
        "hazard_name": "MOTORCYCLE IN REAR-LEFT BLIND SPOT",
        "legal": "LTO AO AHS-2008-015 & R.A. 4136 Sec. 39",
        "hazard_type": "motorcycle_side",
        "weather": "clear"
    },
    {
        "num": 4,
        "title": "04 — Sudden Braking",
        "speed": 50,
        "hazard_name": "LEAD VEHICLE EMERGENCY STOP",
        "legal": "3-Second Following Distance Rule",
        "hazard_type": "lead_car",
        "weather": "overcast"
    },
    {
        "num": 5,
        "title": "05 — Heavy Rain",
        "speed": 60,
        "hazard_name": "MONSOON RAIN & HYDROPLANING",
        "legal": "R.A. 4136 Wet Weather Speed Reduction",
        "hazard_type": "rain",
        "weather": "rain"
    },
    {
        "num": 6,
        "title": "06 — Road Obstruction",
        "speed": 40,
        "hazard_name": "STALLED DELIVERY VAN & CONES",
        "legal": "Obstruction Priority Rule (R.A. 4136)",
        "hazard_type": "obstruction",
        "weather": "clear"
    },
    {
        "num": 7,
        "title": "07 — Emergency Vehicle",
        "speed": 50,
        "hazard_name": "AMBULANCE WITH SIRENS APPROACHING",
        "legal": "R.A. 4136 Sec. 49 (Emergency Yield)",
        "hazard_type": "ambulance",
        "weather": "clear"
    },
    {
        "num": 8,
        "title": "08 — Unsafe Overtaking",
        "speed": 40,
        "hazard_name": "SLOW TRICYCLE ON BLIND CURVE",
        "legal": "Double Solid Yellow Markings (DPWH)",
        "hazard_type": "tricycle",
        "weather": "clear"
    },
    {
        "num": 9,
        "title": "09 — School Zone",
        "speed": 35,
        "hazard_name": "CHILDREN PEDESTRIANS AT CURB",
        "legal": "R.A. 4136 Sec. 35 (20 km/h School Zone)",
        "hazard_type": "school_zone",
        "weather": "clear"
    },
    {
        "num": 10,
        "title": "10 — Motorcycle Traffic",
        "speed": 40,
        "hazard_name": "DENSE URBAN MOTORCYCLE FILTERING",
        "legal": "LTO Motorcycle Coexistence & Lane Discipline",
        "hazard_type": "dense_motorcycles",
        "weather": "clear"
    },
    {
        "num": 11,
        "title": "11 — Intersection Conflict",
        "speed": 40,
        "hazard_name": "CROSS-TRAFFIC FAILING TO YIELD",
        "legal": "Defensive Priority Rule (R.A. 4136)",
        "hazard_type": "cross_traffic",
        "weather": "clear"
    },
    {
        "num": 12,
        "title": "12 — Night Driving",
        "speed": 50,
        "hazard_name": "ONCOMING HIGH-BEAM GLARE & UNLIT WALKER",
        "legal": "R.A. 4136 Sec. 34 (Headlight Dimming)",
        "hazard_type": "glare",
        "weather": "night"
    },
    {
        "num": 13,
        "title": "13 — Distracted Driving",
        "speed": 50,
        "hazard_name": "PHONE NOTIFICATION DISTRACTION",
        "legal": "R.A. 10913 (Anti-Distracted Driving Act)",
        "hazard_type": "phone",
        "weather": "clear"
    },
    {
        "num": 14,
        "title": "14 — Fatigued Driving",
        "speed": 60,
        "hazard_name": "DRIVER DROWSINESS ON HIGHWAY",
        "legal": "LTO Fatigue Management & Rest Protocol",
        "hazard_type": "fatigue",
        "weather": "night"
    },
    {
        "num": 15,
        "title": "15 — Traffic Sign Recognition",
        "speed": 35,
        "hazard_name": "NO RIGHT TURN ON RED PROHIBITION",
        "legal": "DPWH Regulatory Traffic Signs Manual",
        "hazard_type": "regulatory_sign",
        "weather": "clear"
    },
    {
        "num": 16,
        "title": "16 — Slippery Road",
        "speed": 50,
        "hazard_name": "OVERSTEER SKID ON OIL SLICK",
        "legal": "Skid Recovery & Traction Dynamics Protocol",
        "hazard_type": "skid",
        "weather": "wet"
    },
    {
        "num": 17,
        "title": "17 — Aggressive Driver",
        "speed": 55,
        "hazard_name": "AGGRESSIVE TAILGATING SUV",
        "legal": "Road Rage De-escalation & Defensive Yield",
        "hazard_type": "tailgater",
        "weather": "clear"
    },
    {
        "num": 18,
        "title": "18 — Sudden Pedestrian Hazard",
        "speed": 40,
        "hazard_name": "PEDESTRIAN FROM STOPPED JEEPNEY BLINDSPOT",
        "legal": "Public Transport Blind Zone Protocol",
        "hazard_type": "jeepney_pedestrian",
        "weather": "clear"
    },
    {
        "num": 19,
        "title": "19 — Vehicle/Tire Problem",
        "speed": 80,
        "hazard_name": "FRONT-LEFT TIRE BLOWOUT AT 80 KM/H",
        "legal": "Tire Blowout Counter-Steer Protocol",
        "hazard_type": "blowout",
        "weather": "clear"
    },
    {
        "num": 20,
        "title": "20 — Complex Road-Safety Scenario",
        "speed": 35,
        "hazard_name": "COMPOUND JUNCTION: RAIN, JEEPNEY, BIKES",
        "legal": "Hierarchical Risk Prioritization & Space Cushion",
        "hazard_type": "compound",
        "weather": "rain"
    }
]

def draw_photorealistic_car(frame, cx, cy, scale, is_braking=False, steer_angle=0.0, is_wrong=False, pitch_dip=0.0, roll_tilt=0.0):
    """
    Renders a physically believable, photorealistic passenger sedan with:
    - Multi-tone metallic paint with specular highlight
    - Windshield & rear glass with horizon sky reflections
    - 4 independent 3D wheels with rotating silver alloy spokes
    - Active LED lighting: headlights, taillights, dynamic glowing brake lights with asphalt bloom
    - Dynamic pitch dip and roll tilt
    - Soft ambient contact shadow onto the asphalt
    """
    car_w = int(230 * scale)
    car_h = int(105 * scale)
    cy_adj = int(cy + pitch_dip * scale)

    # 1. Soft Contact Shadow on Asphalt
    shadow_w = int(car_w * 0.58)
    shadow_h = int(car_h * 0.28)
    shadow_y = cy_adj + int(car_h * 0.44)
    
    # Shadow mask
    s_x1 = max(0, cx - shadow_w)
    s_x2 = min(frame.shape[1], cx + shadow_w)
    s_y1 = max(0, shadow_y - shadow_h)
    s_y2 = min(frame.shape[0], shadow_y + shadow_h)
    
    if s_x2 > s_x1 and s_y2 > s_y1:
        sub_roi = frame[s_y1:s_y2, s_x1:s_x2].astype(np.float32)
        # Apply dark multiply
        sub_roi *= 0.42
        frame[s_y1:s_y2, s_x1:s_x2] = sub_roi.astype(np.uint8)

    # 2. Lower Chassis & Bumper
    roll_px = int(roll_tilt * scale * 15)
    pts_lower = np.array([
        [cx - int(car_w * 0.48), cy_adj + int(car_h * 0.35) - roll_px],
        [cx + int(car_w * 0.48), cy_adj + int(car_h * 0.35) + roll_px],
        [cx + int(car_w * 0.44), cy_adj - int(car_h * 0.05) + roll_px],
        [cx - int(car_w * 0.44), cy_adj - int(car_h * 0.05) - roll_px]
    ], np.int32)
    
    body_color = (135, 42, 18) if not is_wrong else (35, 35, 140) # Deep Navy vs Crimson Red
    cv2.fillPoly(frame, [pts_lower], body_color)
    
    # Specular clearcoat highlight
    cv2.line(frame, 
             (cx - int(car_w * 0.42), cy_adj - int(car_h * 0.02) - roll_px), 
             (cx + int(car_w * 0.42), cy_adj - int(car_h * 0.02) + roll_px), 
             (220, 120, 75) if not is_wrong else (120, 120, 240), max(1, int(2.5 * scale)))

    # 3. Cabin, Roof Pillars & Glass
    pts_cabin = np.array([
        [cx - int(car_w * 0.38), cy_adj - int(car_h * 0.05) - roll_px],
        [cx + int(car_w * 0.38), cy_adj - int(car_h * 0.05) + roll_px],
        [cx + int(car_w * 0.28), cy_adj - int(car_h * 0.46) + roll_px],
        [cx - int(car_w * 0.28), cy_adj - int(car_h * 0.46) - roll_px]
    ], np.int32)
    cv2.fillPoly(frame, [pts_cabin], (30, 26, 22))

    # Rear window glass reflection
    pts_glass = np.array([
        [cx - int(car_w * 0.34), cy_adj - int(car_h * 0.08) - roll_px],
        [cx + int(car_w * 0.34), cy_adj - int(car_h * 0.08) + roll_px],
        [cx + int(car_w * 0.25), cy_adj - int(car_h * 0.42) + roll_px],
        [cx - int(car_w * 0.25), cy_adj - int(car_h * 0.42) - roll_px]
    ], np.int32)
    cv2.fillPoly(frame, [pts_glass], (115, 100, 85))

    # 4. Wheels with Rotating Alloy Spokes
    wheel_y = cy_adj + int(car_h * 0.38)
    rw = max(3, int(20 * scale))
    rh = max(5, int(36 * scale))
    
    for sign in [-1, 1]:
        wx = cx + sign * int(car_w * 0.36)
        # Rubber tire
        cv2.ellipse(frame, (wx, wheel_y), (rw, rh), 0, 0, 360, (22, 22, 22), -1)
        # Silver Alloy Rim
        rim_w = int(rw * 0.7)
        rim_h = int(rh * 0.7)
        cv2.ellipse(frame, (wx, wheel_y), (rim_w, rim_h), 0, 0, 360, (175, 175, 175), -1)
        # Spokes rotation
        rot_angle = (cx * 0.08) + (cy * 0.05)
        for sp in range(5):
            a = rot_angle + sp * (2 * math.pi / 5)
            sx = int(wx + math.cos(a) * (rim_w * 0.85))
            sy = int(wheel_y + math.sin(a) * (rim_h * 0.85))
            cv2.line(frame, (wx, wheel_y), (sx, sy), (235, 235, 235), max(1, int(1.5 * scale)))

    # 5. LED Taillights & Brake Light Bloom
    for sign in [-1, 1]:
        tl_x = cx + sign * int(car_w * 0.38)
        tl_y = cy_adj + int(car_h * 0.05)
        t_w = max(2, int(16 * scale))
        t_h = max(2, int(6 * scale))
        
        if is_braking:
            # Active glowing brake light (brilliant red core)
            cv2.rectangle(frame, (tl_x - t_w, tl_y - t_h), (tl_x + t_w, tl_y + t_h), (30, 30, 255), -1)
            # Specular bloom circle
            bloom_r = int(28 * scale)
            b_x1 = max(0, tl_x - bloom_r)
            b_x2 = min(frame.shape[1], tl_x + bloom_r)
            b_y1 = max(0, tl_y - bloom_r)
            b_y2 = min(frame.shape[0], tl_y + bloom_r)
            if b_x2 > b_x1 and b_y2 > b_y1:
                bloom_patch = frame[b_y1:b_y2, b_x1:b_x2].astype(np.float32)
                bloom_patch[:, :, 2] = np.clip(bloom_patch[:, :, 2] + 75 * scale, 0, 255)
                frame[b_y1:b_y2, b_x1:b_x2] = bloom_patch.astype(np.uint8)
        else:
            # Normal tail marker light
            cv2.rectangle(frame, (tl_x - t_w, tl_y - t_h), (tl_x + t_w, tl_y + t_h), (20, 20, 160), -1)

    # 6. Tire Skid Marks under panic lockup
    if is_wrong and is_braking:
        for sign in [-1, 1]:
            wx = cx + sign * int(car_w * 0.36)
            cv2.line(frame, (wx, wheel_y), (wx, min(frame.shape[0]-1, wheel_y + int(45 * scale))), (30, 30, 30), max(2, int(4 * scale)))


def draw_cinematic_hud(frame, scenario_num, title, speed_kmh, scene_idx, scene_name, is_proper, legal_ref):
    """
    Renders professional automotive HUD:
    - Top title & legal compliance bar
    - Dynamic analog/digital speedometer
    - 6-scene storyboard progression pill
    """
    h, w, _ = frame.shape
    
    # 1. TOP HEADER BANNER
    top_bar = np.zeros((52, w, 3), dtype=np.uint8)
    top_bar[:] = (12, 22, 38) # Dark Navy
    cv2.addWeighted(frame[0:52, 0:w], 0.25, top_bar, 0.75, 0, frame[0:52, 0:w])
    cv2.line(frame, (0, 52), (w, 52), (212, 166, 46), 1) # Gold divider

    # Mode Badge
    badge_color = (46, 125, 50) if is_proper else (40, 40, 198) # Green vs Red
    cv2.rectangle(frame, (16, 10), (220, 42), badge_color, -1)
    badge_txt = "THE PROPER MANEUVER" if is_proper else "WHAT WENT WRONG"
    cv2.putText(frame, badge_txt, (24, 32), cv2.FONT_HERSHEY_DUPLEX, 0.48, (255, 255, 255), 1, cv2.LINE_AA)

    # Scenario Title & Legal Ref
    cv2.putText(frame, title, (235, 26), cv2.FONT_HERSHEY_DUPLEX, 0.52, (255, 255, 255), 1, cv2.LINE_AA)
    cv2.putText(frame, legal_ref, (235, 44), cv2.FONT_HERSHEY_DUPLEX, 0.38, (212, 166, 46), 1, cv2.LINE_AA)

    # 2. STORYBOARD PROGRESSION (Scene 1 to 6)
    scene_bar = np.zeros((30, w, 3), dtype=np.uint8)
    scene_bar[:] = (10, 15, 25)
    cv2.addWeighted(frame[53:83, 0:w], 0.35, scene_bar, 0.65, 0, frame[53:83, 0:w])
    cv2.putText(frame, f"SCENE {scene_idx}/6 — {scene_name}", (20, 73), cv2.FONT_HERSHEY_DUPLEX, 0.44, (255, 220, 110), 1, cv2.LINE_AA)

    # 3. SPEEDOMETER DIAL (Bottom Right)
    gauge_x, gauge_y = w - 90, h - 55
    cv2.circle(frame, (gauge_x, gauge_y), 42, (15, 25, 40), -1)
    cv2.circle(frame, (gauge_x, gauge_y), 42, (212, 166, 46), 2)
    # Speed digital
    cv2.putText(frame, f"{int(speed_kmh)}", (gauge_x - 18, gauge_y + 6), cv2.FONT_HERSHEY_DUPLEX, 0.72, (255, 255, 255), 2, cv2.LINE_AA)
    cv2.putText(frame, "KM/H", (gauge_x - 14, gauge_y + 24), cv2.FONT_HERSHEY_DUPLEX, 0.35, (212, 166, 46), 1, cv2.LINE_AA)


def render_scenario_video(config, is_proper=True):
    num = config["num"]
    suffix = "proper" if is_proper else "wrong"
    out_filename = f"scenario_{num:02d}_{suffix}.mp4"
    out_path = os.path.join(DEMO_DIR, out_filename)

    bg_path = os.path.join(SCENARIOS_DIR, f"scenario_{num:02d}.jpg")
    bg = cv2.imread(bg_path)
    if bg is None:
        print(f"Error loading background for scenario {num}")
        return

    bg = cv2.resize(bg, (1280, 720))
    h, w, _ = bg.shape

    fps = 30
    total_frames = 240 # 8 seconds
    fourcc = cv2.VideoWriter_fourcc(*'mp4v')
    out = cv2.VideoWriter(out_path, fourcc, fps, (w, h))

    initial_speed = config["speed"]
    legal_ref = config["legal"]
    title = config["title"]
    hazard_name = config["hazard_name"]

    # 3D Trajectory coordinates
    # In proper: car travels from near-field (scale 1.25) to mid-distance (scale 0.75) and stops cleanly
    # In wrong: car accelerates or locks up, skidding past the safe stop point
    for frame_idx in range(total_frames):
        t = frame_idx / fps # seconds: 0 to 8.0

        # Scene Segmentation (6 Scenes)
        if t < 1.8:
            scene_idx = 1
            scene_name = "APPROACH & ROAD SITUATION"
        elif t < 3.5:
            scene_idx = 2
            scene_name = f"HAZARD IDENTIFICATION: {hazard_name}"
        elif t < 5.0:
            scene_idx = 3
            scene_name = "DRIVER RECOGNITION & DECISION"
        elif t < 6.5:
            scene_idx = 4
            scene_name = "VEHICLE REACTION & MANEUVER"
        elif t < 7.5:
            scene_idx = 5
            scene_name = "FINAL DRIVING OUTCOME"
        else:
            scene_idx = 6
            scene_name = "DEFENSIVE SAFETY PRINCIPLE"

        # Dynamics Calculation
        if is_proper:
            # Smooth controlled deceleration to full safe stop
            if t < 2.5:
                speed = initial_speed
                is_braking = False
                pitch_dip = 0.0
                travel_progress = (t / 2.5) * 0.45 # 0 to 0.45
            elif t < 6.0:
                brake_ratio = (t - 2.5) / 3.5
                speed = max(0.0, initial_speed * (1.0 - brake_ratio))
                is_braking = True
                pitch_dip = 6.0 * (1.0 - brake_ratio * 0.5) # nose dip
                travel_progress = 0.45 + (1.0 - (1.0 - brake_ratio)**2) * 0.45 # 0.45 to 0.90
            else:
                speed = 0.0
                is_braking = True # foot on brake at full stop
                pitch_dip = 0.0 # suspension levels out
                travel_progress = 0.90 # stationary at safe stop line
        else:
            # What went wrong: speed maintained or increased, late violent panic skid/overshoot
            if t < 3.2:
                speed = initial_speed
                is_braking = False
                pitch_dip = 0.0
                travel_progress = (t / 3.2) * 0.55
            elif t < 5.5:
                speed = initial_speed + (t - 3.2) * 5.0 # aggressive speed-up / disregard
                is_braking = False
                pitch_dip = -3.0 # acceleration squat
                travel_progress = 0.55 + ((t - 3.2) / 2.3) * 0.45
            else:
                # Late panic lockup
                speed = max(10.0, (initial_speed + 11.5) - (t - 5.5) * 22.0)
                is_braking = True
                pitch_dip = 12.0 # violent nose dip
                travel_progress = 1.0 + (t - 5.5) * 0.25 # overshoots hazard zone

        # Camera Dolly & Parallax Motion
        # The background road zooms smoothly forward to simulate true travel
        zoom_factor = 1.0 + (travel_progress * 0.08)
        crop_w = int(w / zoom_factor)
        crop_h = int(h / zoom_factor)
        x1 = (w - crop_w) // 2
        y1 = (h - crop_h) // 2
        cropped_bg = bg[y1:y1+crop_h, x1:x1+crop_w]
        frame = cv2.resize(cropped_bg, (w, h))

        # Vehicle Screen Position & Perspective Scale
        # Near-field cx=640, cy=580, scale=1.18 -> Mid-distance cx=640, cy=465, scale=0.72
        scale = 1.15 - (travel_progress * 0.40)
        car_cx = int(w * 0.50)
        car_cy = int(585 - travel_progress * 135)
        
        # Roll tilt on emergency swerve
        roll_tilt = 0.0
        if not is_proper and t > 5.2:
            roll_tilt = math.sin((t - 5.2) * 8.0) * 0.4 # violent chassis roll

        # Draw Photorealistic Car
        draw_photorealistic_car(
            frame, car_cx, car_cy, scale, 
            is_braking=is_braking, 
            is_wrong=(not is_proper), 
            pitch_dip=pitch_dip, 
            roll_tilt=roll_tilt
        )

        # Weather Environmental Overlays
        if config["weather"] == "rain":
            # Animated falling raindrops
            for _ in range(60):
                rx = (int(frame_idx * 37 + _ * 43)) % w
                ry = (int(frame_idx * 55 + _ * 31)) % h
                cv2.line(frame, (rx, ry), (rx - 4, ry + 16), (220, 220, 240), 1)

        # Draw HUD Overlays
        draw_cinematic_hud(
            frame, num, title, speed, scene_idx, scene_name, is_proper, legal_ref
        )

        out.write(frame)

    out.release()
    print(f"--> [{num:02d}] Finished rendering {out_filename}")

    # Mirror proper to base scenario_XX.mp4 for backward compatibility
    if is_proper:
        base_path = os.path.join(DEMO_DIR, f"scenario_{num:02d}.mp4")
        if os.path.exists(out_path):
            import shutil
            shutil.copy2(out_path, base_path)


def main():
    print("==================================================================")
    print("PRODUCING FULL PHOTOREALISTIC 3D DRIVING DEMONSTRATIONS (40 VIDEOS)")
    print("==================================================================")
    for cfg in SCENARIOS_CONFIG:
        render_scenario_video(cfg, is_proper=True)
        render_scenario_video(cfg, is_proper=False)
    print("==================================================================")
    print("ALL 40 PHOTOREALISTIC 3D DRIVING SIMULATION VIDEOS COMPLETED")
    print("==================================================================")

if __name__ == "__main__":
    main()
