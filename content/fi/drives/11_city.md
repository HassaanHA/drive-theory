# Finland - a city street with trams: the tram warning sign, rails in the street, passing a tram on the right,
# passengers at a stop in the middle of the street, a tram from the left at an equal junction, and a roundabout.
# Format: content/DRIVES.md
ID: city
T: Raitiovaunut ja liikenneympyrä || Spårvagnar och cirkulationsplats || Trams and a roundabout
D: Kaupungissa raitiovaunujen kanssa: ohittaminen oikealta, matkustajat pysäkillä, risteys raitiovaunun kanssa ja liikenneympyrä. || I staden med spårvagnar: omkörning till höger, passagerare vid hållplatsen, en korsning med spårvagn och en cirkulationsplats. || In the city with trams: passing on the right, passengers at a stop, a junction with a tram, and a roundabout.
L: 800

@0 road town lanes=2
@0 speed 40
@0 tramway to=420 x=1.6
@0 tramway to=420 x=-1.6

# 1. The tram warning sign, and rails in the street.
@70 sign right A25
@48 ask sign-A25
@110 ask ra-16

# 2. A tram goes our way more slowly: we pass it on the right.
@0 tram always : 1.6,140 | 28s 1.6,300 | wait 40s | 20s 1.6,400
@0 tram colour=0 face=front : -1.6,520 | 60s -1.6,-380
@178 ask pl-18

# 3. The tram stops in the middle of the street; passengers cross our lane.
@222 speed 20
@262 ask vu-24
@290 pedestrian colour=1 face=right : 3.0,312 | 2s 3.0,312 | 6s 8.0,312
@290 pedestrian colour=4 face=right : 3.0,316 | 3.5s 3.0,316 | 6s 8.0,316
@290 pedestrian colour=7 face=left : 8.0,320 | 3s 8.0,320 | 6s 3.0,320
@296 stop 1
@296.3 ask ra-17
@296.6 stop 7
@340 speed 40

# 4. An equal junction: a tram comes from the left.
@420 road town
@500 junction both tram=yes
@420 tram colour=0 face=right : -60,498.3 | 16s 60,498.3
@484 ask rw-58
@492.5 stop 2
@492.8 ask ra-20
@493.1 stop 3

# 5. A roundabout.
@590 sign right A24
@565 ask sign-A24
@682 sign right D2,B5
@655 ask rw-45
@640 speed 25
@700 roundabout r=9
@657 car colour=6 : -10.8,706.2 | 0.70s -12.4,701.6 | 0.70s -12.1,696.8 | 0.70s -9.9,692.4 | 0.70s -6.3,689.2 | 0.70s -1.6,687.6 | 0.70s 3.2,687.9 | 0.70s 7.6,690.1 | 0.70s 10.8,693.8 | 0.70s 12.4,698.4 | 4s 50,698.3
@671 car colour=1 : -10.8,706.2 | 0.70s -12.4,701.6 | 0.70s -12.1,696.8 | 0.70s -9.9,692.4 | 0.70s -6.3,689.2 | 0.70s -1.6,687.6 | 0.70s 3.2,687.9 | 0.70s 7.6,690.1 | 0.70s 10.8,693.8 | 0.70s 12.4,698.4 | 4s 50,698.3
@680.3 stop 1
@680.6 ask pl-31
@680.9 stop 3
@683 cut 720
