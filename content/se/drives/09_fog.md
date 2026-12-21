# Thick fog on a country road: speed for the view, fog lights, the rear fog light, and a queue.
ID: fog
T: Dimma || Fog
D: Tät dimma på landsvägen: hastighet, dimljus och dimbakljus. || Thick fog on a country road: speed, fog lights and the rear fog light.
W: fog
L: 1000

@0 road rural
@0 speed 50

# 1. The limit is 90 km/h but we can only see about 50 metres.
@40 ask sp-10

# 2. Front fog lights.
@200 ask li-06

# 3. A car ahead appears out of the fog: its rear fog light is on.
@0 car colour=1 always : 1.75,120 | 61.3s 1.75,800 | 2s 1.75,815 | 2s 1.75,825 | 2s 1.75,830 | wait 16s | 3s~ 1.75,840 | 40s 1.75,1160
@372 ask li-07
@390 speed 40

# 4. The queue stops and a car stops close behind us.
@820 stop 1
@820.3 ask li-43
@820.6 stop 17
