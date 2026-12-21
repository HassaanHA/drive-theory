# Finland - heavy rain on the motorway: lights in the daytime, spray from a lorry, front fog lights, an emergency
# stopping place, and aquaplaning. Format: content/DRIVES.md
ID: rain
T: Sadetta moottoritiellä || Regn på motorvägen || Rain on the motorway
D: Rankkasade moottoritiellä: valot, vesiroiske, sumuvalot, hätäpysäyttämispaikka ja vesiliirto. || Kraftigt regn på motorvägen: ljus, vattenstänk, dimljus, en nödstoppsplats och vattenplaning. || Heavy rain on the motorway: lights, spray, fog lights, an emergency stopping place and aquaplaning.
W: rain
L: 1350

@0 road motorway lanes=2
@0 speed 100

# 1. Daytime, but the rain makes it hard to see.
@50 ask li-03

# 2. A lorry ahead throws up spray. What raises the risk of aquaplaning?
@0 truck colour=4 always : 5.4,160 | 60s 5.4,1493
@300 ask sp-39

# 3. Overtaking the lorry in heavy rain: front fog lights may be used.
@520 steer 1.8 len=60
@560 ask li-08
@860 steer 5.4 len=60

# 4. An emergency stopping place on the motorway.
@1000 sign right E21
@975 ask mw-31

# 5. The car starts to float on the water.
@1200 ask sp-38
