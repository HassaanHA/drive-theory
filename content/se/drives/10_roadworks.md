# Road works: the warning sign, a temporary limit with nobody working, a closed lane where oncoming traffic goes
# first, the end of the works and of the temporary limit, works without a speed sign, and a car parked on our side.
ID: roadworks
T: Vägarbete || Road works
D: Vägarbeten på landsvägen: skyltar, tillfällig hastighet, ett avstängt körfält och hinder på vår sida. || Road works on a country road: signs, a temporary limit, a closed lane and obstacles on our side.
L: 1120

@0 road rural
@0 speed 70

# 1. The road works sign and a temporary 50 km/h limit; it is Sunday and nobody is working.
@150 sign right A20
@125 ask sign-A20
@200 sign right C31
@178 ask sp-38
@185 speed 50

# 2. Our lane is closed: oncoming traffic goes first. A flashing amber lamp marks the barrier.
@260 works to=400 side=right taper=20
@238 car colour=5 face=front : -1.75,340 | 14s -1.75,100
@242 stop 1
@242.3 ask ma-35
@242.6 stop 5
@247 steer -1.3 len=15
@405 steer 1.75 len=20

# 3. The end of the works, and the end of the temporary limit.
@430 sign right A21
@440 sign right C32
@408 ask sign-A21
@418 ask sp-17
@445 speed 70

# 4. Works on the other side of the road, but no speed sign.
@650 works to=760 side=left taper=20
@700 truck colour=6 beacon always face=front : -2.0,712
@680 pedestrian colour=5 always face=right : -0.9,690
@628 ask sp-22
@620 speed 50
@780 speed 70

# 5. A car parked on our side of the narrow road, and a car coming towards us.
@950 car colour=0 always : 1.9,950
@905 car colour=3 face=front : -1.75,1050 | 16s -1.75,770
@928 stop 1
@928.3 ask pl-13
@928.6 stop 5
@932 steer -1.2 len=12
@958 steer 1.75 len=15
