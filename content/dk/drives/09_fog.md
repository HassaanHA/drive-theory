# Thick fog on a country road: speed for the view, the rear fog light, fog lights, fast drivers overtaking, and
# switching the rear fog light off again in slow traffic.
ID: fog
T: Tåge || Fog
D: Tæt tåge på landevejen: hastighed, tågelygter og at blive overhalet. || Thick fog on a country road: speed, fog lights and being overtaken.
W: fog
L: 1000

@0 road rural
@0 speed 60

# 1. The limit is 80 km/h, but the fog is thick.
@40 ask sp-55

# 2. A slower car appears out of the fog: its rear lights are hard to see.
@0 car colour=1 always : 1.75,130 | 61.6s 1.75,900 | 2s 1.75,915 | 2s 1.75,925 | 2s 1.75,933 | 40s 1.75,1093
@258 ask li-25
@285 speed 45

# 3. Fog lights.
@450 ask li-45

# 4. Drivers overtake fast in the fog.
@500 car colour=4 : -1.75,470 | 8.5s -1.75,682 | 2s 1.75,732 | 60s 1.75,2232
@520 car colour=6 : -1.75,488 | 9s -1.75,713 | 2s 1.75,763 | 60s 1.75,2263
@551 ask sa-37
@600 pedestrian colour=7 face=front : 4.6,720 | 80s 4.6,620

# 5. Slow traffic close together: the rear fog light dazzles the driver behind.
@935 speed 15
@962 ask li-26
