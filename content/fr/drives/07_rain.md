# France - heavy rain on the motorway: lights, spray from a lorry, and aquaplaning. Format: content/DRIVES.md
ID: rain
T: Pluie sur l'autoroute || Rain on the motorway
D: Une forte pluie sur l'autoroute : les feux, les projections d'un camion et l'aquaplaning. || Heavy rain on the motorway: lights, spray from a lorry and aquaplaning.
W: rain
L: 1250

@0 road motorway lanes=2
@0 speed 100

# 1. Poor visibility: dipped beam by day
@50 ask li-14

# 2. Overtaking a lorry in its spray
@0 truck colour=0 always : 5.4,150 | 60s 5.4,1483
@540 steer 1.8 len=60
@575 ask jo-08
@860 steer 5.4 len=60

# 3. Water on the road
@960 ask wi-18
@1050 ask wi-19 sp-05
