# Heavy rain on the motorway: lights, the first rain after a dry spell, overtaking a lorry in its spray, and
# aquaplaning.
ID: rain
T: Regn på motorvägen || Rain on the motorway
D: Kraftigt regn på motorvägen: ljus, halka, vattenplaning och en lastbil som stänker. || Heavy rain on the motorway: lights, slippery roads, aquaplaning and a lorry throwing up spray.
W: rain
L: 1250

@0 road motorway lanes=2
@0 speed 100

# 1. Poor visibility: our rear lights must be on.
@50 ask li-22

# 2. The first rain after a dry spell.
@0 truck colour=0 always : 5.4,150 | 60s 5.4,1483
@300 ask sa-47

# 3. Overtaking a lorry in its spray; worn tyres.
@540 steer 1.8 len=60
@575 ask ve-09
@860 steer 5.4 len=60

# 4. The car starts to float on the water.
@1050 ask ve-10
