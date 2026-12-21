# Heavy rain on the motorway: lights, a longer gap, aquaplaning, and a tunnel where the rain stops for a while.
ID: rain
T: Regn på motorvejen || Rain on the motorway
D: Kraftig regn på motorvejen: lys, afstand, vandplaning og en tunnel. || Heavy rain on the motorway: lights, distance, aquaplaning and a tunnel.
W: rain
L: 1620

@0 road motorway lanes=2
@0 speed 110

# 1. Poor visibility in the rain: are our rear lights on?
@0 car colour=0 always : 5.4,70 | 130s 5.4,3684
@50 ask li-23

# 2. The gap to the car in front.
@250 ask mw-47
@260 speed 100
@300 car colour=4 : 1.8,240 | 30s 1.8,1290

# 3. Water on the road.
@700 ask sa-38

# 4. A tunnel: the rain stops inside.
@900 sign right A44
@875 ask sign-A44
@995 sign right E35
@965 ask sign-E35
@1000 tunnel to=1350

# 5. Out in the rain again: fog lights?
@1450 ask li-05
