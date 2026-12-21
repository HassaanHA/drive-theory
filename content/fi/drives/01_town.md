# Finland - a drive into town. Format: content/DRIVES.md
ID: town
T: Kaupunkiin || In till stan || Into town
D: Taajamamerkki, suojatie, bussi pysäkillä, tasa-arvoinen risteys, liikennevalot ja pallo pysäköityjen autojen välissä. || Tätortsmärke, övergångsställe, buss vid hållplats, likvärdig korsning, trafikljus och en boll mellan parkerade bilar. || A built-up area sign, a pedestrian crossing, a bus at a stop, an equal junction, traffic lights and a ball between parked cars.
W: day
L: 1180

@0 road rural
@0 speed 80
@40 curve -8 90
@60 car colour=4 : -1.75,260 | 9s -1.75,40

# 1. Into a built-up area
@130 ask sign-E22 sp-01
@158 sign right E22
@158 speed 50
@172 road town cycle=yes

# 2. A pedestrian waiting at a crossing
@260 crossing
@262 sign right E1
@232 ask vu-01 vu-02
@236 pedestrian colour=5 always : 6.8,261 | 9.5s -6.8,261
@254 stop 6.5
@300 car colour=0 : -1.6,470 | 11s -1.6,300
@330 bike colour=3 : 4.6,360 | 30s 4.6,500

# 3. A bus pulling out from its stop
@380 road town
@466 sign right E6
@415 ask rw-18 rw-19
@418 bus always blink=left : 1.6,452 | wait 1.5s | 5s~ 1.6,482 | 14s 1.6,682
@436 stop 3
@505 cut 700

# 4. An equal T-junction: a car from the right turns left
@820 junction right
@790 ask rw-02 rw-37
@772 car colour=2 blink=left : 12,821.7 | 2s 6,821.7 | 2.5s~ -1.6,818 | 12s -1.6,700
@812 stop 4

# 5. Traffic lights turning yellow
@940 junction both
@934.5 lights right trigger=910 green@-99 amber@-0.3 red@3 red_amber@11 green@12.5
@910 ask rw-48
@931.6 stop 9.5
@950 car colour=6 : -1.6,1080 | 9s -1.6,960

# 6. Parked cars, then a ball rolls out between them
@1000 road town centre=none
@1000 steer -0.1 len=25
@1000 speed 40
@1072 car always colour=1 face=back : 2.4,1072
@1079 car always colour=4 face=back : 2.4,1079
@1099 car always colour=0 face=back : 2.4,1099
@1105 van always colour=3 face=back : 2.4,1105
@1118 car always colour=6 face=back : 2.4,1118
@1064 ball : 3.6,1095 | 2.2s -4.2,1096
@1064 child colour=4 always face=left : 4.4,1094.5 | wait 2.2s | 1.1s~ 1.4,1094.5 | wait 2s | 1.2s 4.4,1094.5
@1072 ask vu-38
@1083 stop 4.5
@1084 speed 30
