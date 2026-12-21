# Germany - in a city with trams: a tram stop without an island, overtaking a tram, and a roundabout. Format: content/DRIVES.md
ID: city
T: Straßenbahn und Kreisverkehr || Trams and a roundabout
D: In der Stadt mit Straßenbahnen: eine Haltestelle ohne Insel, Überholen einer Straßenbahn und ein Kreisverkehr. || In the city with trams: a stop without an island, overtaking a tram and a roundabout.
L: 1040

@0 road town lanes=2
@0 speed 40
@0 tramway to=520 x=1.6
@0 tramway to=520 x=-1.6

# 1. Meeting a tram
@40 tram face=front : -1.6,180 | 60s -1.6,-298
@80 ask pa-41

# 2. A tram stops; passengers cross our lane to get on
@0 tram always : 1.6,232 | wait 80s
@175 pedestrian colour=3 : 7.2,226 | 4s 3.1,226 | wait 60s
@175 pedestrian colour=1 : 7.2,222 | 5s 3.1,222 | wait 60s
@196 ask vu-25
@205 stop 6
@206 speed 7
@245 speed 40

# 3. Overtaking a tram going our way
@300 tram always : 1.6,345 | 25s 1.6,480
@330 ask pl-13

# 4. A roundabout
@520 road town
@932 sign right 215,205
@905 ask rw-36
@890 speed 25
@950 roundabout r=9
@907 car colour=6 : -10.8,956.2 | 0.70s -12.4,951.6 | 0.70s -12.1,946.8 | 0.70s -9.9,942.4 | 0.70s -6.3,939.2 | 0.70s -1.6,937.6 | 0.70s 3.2,937.9 | 0.70s 7.6,940.1 | 0.70s 10.8,943.8 | 0.70s 12.4,948.4 | 4s 50,948.3
@921 car colour=1 : -10.8,956.2 | 0.70s -12.4,951.6 | 0.70s -12.1,946.8 | 0.70s -9.9,942.4 | 0.70s -6.3,939.2 | 0.70s -1.6,937.6 | 0.70s 3.2,937.9 | 0.70s 7.6,940.1 | 0.70s 10.8,943.8 | 0.70s 12.4,948.4 | 4s 50,948.3
@930.3 stop 1
@930.6 ask rw-37 rw-38
@930.9 stop 3
@933 cut 970
