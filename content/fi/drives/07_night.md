# Finland - a country road at night: dipping for an oncoming car, being dazzled, a pedestrian and a car at once,
# pedestrians with and without a reflector, an elk in the road, and a lit village street. Format: content/DRIVES.md
ID: night
T: Pimeällä maantiellä || På landsväg i mörker || A country road in the dark
D: Kauko- ja lähivalot, häikäisy, jalankulkijat heijastimen kanssa ja ilman, hirvi tiellä ja valaistu kylänraitti. || Hel- och halvljus, bländning, fotgängare med och utan reflex, en älg på vägen och en upplyst bygata. || Main and dipped beams, dazzle, pedestrians with and without a reflector, an elk on the road and a lit village street.
W: night
L: 2200

@0 road rural
@0 speed 80
@0 beam high

# 1. An oncoming car: dip in good time.
@200 car colour=3 face=front : -1.75,640 | 40s -1.75,-240
@345 ask li-05
@352 beam low
@410 beam high

# 2. The next oncoming car keeps its main beam on.
@520 car colour=1 face=front : -1.75,860 | 40s -1.75,-20
@540 beam low
@660 ask ha-32
@672 speed 70

# 3. Still on dipped beam: our speed must suit the short lit area.
@700 ask sp-12
@760 beam high
@760 speed 80

# 4. A pedestrian walks ahead on our verge, and a car is coming.
@820 pedestrian colour=2 : 4.3,960 | 60s 4.3,1044
@840 car colour=5 face=front : -1.75,1010 | 40s -1.75,130
@880 ask li-42
@890 beam low
@890 speed 60

# 5. Two people walk towards us on the left verge: only one wears a reflector.
@1000 pedestrian colour=7 reflector face=front : -4.5,1150 | 90s -4.5,1024
@1000 pedestrian colour=2 face=front : -4.5,1160 | 90s -4.5,1034
@1080 ask sa-30
@1130 beam high
@1130 speed 80

# 6. Elk country: something stands in the road far ahead.
@1250 sign right A20.1
@1225 ask sign-A20.1
@1250 moose face=left always : 0.6,1460 | wait 14s | 6s -14,1460
@1310 ask ha-23
@1320 speed 40
@1500 speed 80

# 7. A lit village street, with traffic.
@1900 road town
@1885 beam low
@1880 speed 50
@1872 ask li-04
@1900 car colour=4 face=front : -1.6,2080 | 30s -1.6,1600
@1900 car colour=0 : 1.6,1960 | 30s 1.6,2380
@1990 ask li-41
