# Norway - thick fog on a country road: speed for the view, fog lights, dipped beam, and a queue. Format: content/DRIVES.md
ID: fog
T: Tåke || Fog
D: Tett tåke på landevegen: fart etter sikten, tåkelys, nærlys og en kø. || Thick fog on a country road: speed for the view, fog lights, dipped beam and the end of a queue.
W: fog
L: 1000

@0 road rural
@0 speed 50

# 1. We can see only a short way
@40 ask sm-16

# 2. Fog lights
@200 ask li-06

# 3. A car ahead appears out of the fog: why high beam does not help
@0 car colour=1 always : 1.75,120 | 61.3s 1.75,800 | 2s 1.75,815 | 2s 1.75,825 | 2s 1.75,830 | wait 16s | 3s~ 1.75,840 | 40s 1.75,1160
@372 ask wi-14
@390 speed 40

# 4. The queue stops
@790 ask hz-11
@820 stop 18
