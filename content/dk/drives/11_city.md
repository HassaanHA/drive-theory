# In town with light rail: passing a tram at a stop, a tram beside us before a zebra crossing, trams at junctions with
# and without signs, and a roundabout.
ID: city
T: Letbane og rundkørsel || Light rail and roundabouts
D: I byen med letbane: sporvogne ved stoppesteder og i kryds, og en rundkørsel. || In town with light rail: trams at stops and junctions, and a roundabout.
L: 880

@0 road town lanes=2
@0 speed 40
@0 tramway to=420 x=1.6

# 1. A tram has stopped at a stop: we pass it on the right, slowly, watching for its passengers.
@0 tram always : 1.6,200
@232 sign left E30 x=-0.5
@165 ask pl-31
@185 speed 15
@190 pedestrian colour=1 face=right : 3.0,216 | 1s 3.0,216 | 6s 8.5,216
@191 pedestrian colour=4 face=right : 3.0,219.5 | 1.5s 3.0,219.5 | 6s 8.5,219.5
@196 ask ra-15
@240 speed 30

# 2. A tram stands beside our lane just before a zebra crossing: we may not drive past it.
@0 tram colour=0 always : 1.6,298
@332 crossing
@296 pedestrian colour=6 face=right : -5,332.5 | 9.5s 8.5,332.5
@303 ask ra-26
@326.5 stop 7

# 3. A junction without signs: a tram comes from the right, and the right-hand rule applies to it too.
@420 road town
@480 junction both tram=yes
@455 tram colour=0 face=left : 60,481.7 | 16s -60,481.7
@472.5 stop 1
@472.8 ask ra-13
@473.1 stop 7

# 4. A give-way sign with a light-rail plate: trams from both sides.
@600 junction both give=us tram=yes
@593 sign right B11
@550 tram colour=0 face=right : -60,598.3 | 16s 60,598.3
@590.5 stop 1
@590.8 ask ra-14
@591.1 stop 6

# 5. A roundabout: give way to the traffic in it, signal right before leaving.
@700 sign right A16
@685 ask sign-A16
@740 speed 25
@800 roundabout r=8
@782 sign right B11,D12
@776 car colour=2 : -10.0,805.8 | 0.65s -11.4,801.5 | 0.65s -11.1,797.0 | 0.65s -9.1,793.0 | 0.65s -5.8,790.0 | 0.65s -1.5,788.6 | 0.65s 3.0,788.9 | 0.65s 7.0,790.9 | 0.65s 10.0,794.2 | 0.65s 11.4,798.5 | 4s 50,798.3
@781 stop 1
@758 ask rw-47
@781.3 ask rw-46 rw-49
@781.6 stop 3
@783 cut 820
