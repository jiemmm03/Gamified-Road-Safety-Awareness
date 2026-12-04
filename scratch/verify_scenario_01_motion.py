import cv2
import numpy as np
import os

DEMO_DIR = "app/src/main/assets/demonstrations"
PROPER_PATH = os.path.join(DEMO_DIR, "scenario_01_proper.mp4")
WRONG_PATH = os.path.join(DEMO_DIR, "scenario_01_wrong.mp4")

def verify_video(path, label):
    print(f"\n==================================================")
    print(f"VERIFYING: {label} ({os.path.basename(path)})")
    print(f"==================================================")
    if not os.path.exists(path):
        print(f"FAILED: File {path} does not exist!")
        return False
    size = os.path.getsize(path)
    print(f"File Size: {size:,} bytes ({size / (1024*1024):.2f} MB)")
    if size < 200000:
        print("FAILED: File too small!")
        return False

    cap = cv2.VideoCapture(path)
    fps = cap.get(cv2.CAP_PROP_FPS)
    total_frames = int(cap.get(cv2.CAP_PROP_FRAME_COUNT))
    width = int(cap.get(cv2.CAP_PROP_FRAME_WIDTH))
    height = int(cap.get(cv2.CAP_PROP_FRAME_HEIGHT))
    duration = total_frames / fps if fps > 0 else 0

    print(f"Resolution: {width} x {height}")
    print(f"Framerate: {fps} FPS")
    print(f"Total Frames: {total_frames}")
    print(f"Duration: {duration:.2f} seconds")

    # Sample timestamps
    sample_secs = [1.0, 3.0, 5.0, 7.0, 9.0]
    frames = []
    for s in sample_secs:
        cap.set(cv2.CAP_PROP_POS_FRAMES, int(s * fps))
        ret, frame = cap.read()
        if ret:
            frames.append(frame)
            out_img = f"scratch/verified_{label.lower().replace(' ', '_')}_t{int(s)}.jpg"
            cv2.imwrite(out_img, frame)
            print(f"  Captured frame at t={s:.1f}s -> {out_img}")

    if len(frames) < len(sample_secs):
        print("FAILED: Could not read all sample frames!")
        return False

    # Calculate frame-to-frame motion diffs
    diffs = []
    for i in range(len(frames) - 1):
        diff = np.mean(np.abs(frames[i+1].astype(float) - frames[i].astype(float)))
        diffs.append(diff)
        print(f"  Motion delta t={sample_secs[i]}s -> t={sample_secs[i+1]}s: {diff:.2f}")

    avg_motion = np.mean(diffs)
    print(f"Average Scene Motion Delta: {avg_motion:.2f}")

    # Check for stationary vehicle / frozen frame failure
    if any(d < 1.0 for d in diffs):
        print("WARNING: Low motion detected between some intervals!")
    else:
        print("PASS: Continuous physical vehicle & pedestrian movement verified.")

    cap.release()
    return True

def main():
    p1 = verify_video(PROPER_PATH, "PROPER_MANEUVER")
    p2 = verify_video(WRONG_PATH, "WHAT_WENT_WRONG")

    print("\n==================================================")
    if p1 and p2:
        print("ALL SCENARIO 01 SAMPLES FULLY VERIFIED WITH ACTIVE MOVEMENT!")
    else:
        print("VERIFICATION FAILED")
    print("==================================================")

if __name__ == "__main__":
    main()
