import cv2
import numpy as np

img = cv2.imread('app/src/main/assets/scenarios/scenario_01.jpg')
h, w, _ = img.shape

# Let's save a downsampled thumbnail or inspect slices
# Road is typically in the bottom half (y from h//2 to h)
road_slice = img[int(h*0.5):, :]
sky_slice = img[:int(h*0.4), :]
print("Average road color BGR:", np.mean(road_slice, axis=(0,1)))
print("Average sky/bg color BGR:", np.mean(sky_slice, axis=(0,1)))
