# Germany - thick fog on a country road: speed for the view, fog lamps, the rear fog lamp, and a queue. Format: content/DRIVES.md
ID: fog
T: Nebel || Fog
D: Dichter Nebel auf der Landstraße: Geschwindigkeit, Nebelscheinwerfer, Nebelschlussleuchte und ein Stauende. || Thick fog on a country road: speed, fog lamps, the rear fog lamp and the end of a queue.
W: fog
L: 1000

@0 road rural
@0 speed 50

# 1. We can see only about 40 metres
@40 ask sp-05

# 2. Front fog lamps
@200 ask li-08

# 3. A car ahead appears out of the fog: its rear fog lamp is on
@0 car colour=1 always : 1.75,120 | 61.3s 1.75,800 | 2s 1.75,815 | 2s 1.75,825 | 2s 1.75,830 | wait 16s | 3s~ 1.75,840 | 40s 1.75,1160
@372 ask li-09
@390 speed 40

# 4. The queue stops
@820 stop 1
@820.3 ask wi-32
@820.6 stop 17
