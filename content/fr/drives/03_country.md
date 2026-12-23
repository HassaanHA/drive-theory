# France - a country road, a level crossing with barriers, and onto the motorway. Format: content/DRIVES.md
ID: country
T: Route et autoroute || Country road and motorway
D: Sortie d'agglomération, un chevreuil, un passage à niveau dont les barrières se baissent, l'entrée sur l'autoroute et le dépassement d'un camion. || Leaving a built-up area, a deer, a level crossing whose barriers come down, joining the motorway and overtaking a lorry.
W: day
L: 2300

@0 road rural
@0 speed 50
@20 ask sign-EB20 sg-48
@45 sign right EB20
@45 speed 80
@120 curve 12 110
@150 car colour=0 : -1.75,420 | 12s -1.75,80

# 1. Deer crossing
@300 sign right A15b
@275 ask sign-A15b
@330 curve -9 100
@432 speed 40
@445 deer always face=left : 7,470 | wait 1s | 4s -12,474
@462 stop 1
@462.3 ask jo-12
@462.6 stop 2
@520 speed 70

# 2. A level crossing with barriers: the warning sign, then the barriers come down
@560 sign right A7
@535 ask sign-A7 ra-13
@695 ask ra-04
@795 sign right G1
@800 rail trigger=760 down=0 up=14
@768 ask ra-24
@770 train colour=1 : 125,800 | 8s -125,800
@787 stop 11
@787.3 ask ra-15
@787.6 stop 4

# 3. Onto the motorway from the acceleration lane
@930 cut 1500
@1500 road motorway merge=yes
@1500 steer 9 len=0
@1500 speed 100
@1512 sign right C207
@1500 car colour=4 : 5.4,1512 | 3s 5.4,1597 | 3s~ 1.8,1680 | 30s 1.8,2600
@1530 ask mw-03 mw-02
@1580 steer 5.4 len=80
@1700 road motorway
@1700 ask sp-04
@1700 speed 120

# 4. Overtaking a lorry
@1750 truck colour=2 : 5.4,1800 | 60s 5.4,3120
@1838 steer 1.8 len=60
@1900 ask pl-40
@2010 ask pl-11
@2015 steer 5.4 len=60
