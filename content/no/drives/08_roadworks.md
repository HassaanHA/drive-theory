# Norway - road works on a country road: the warning sign, a temporary limit, a closed lane where oncoming traffic goes
# first, the end of the works, workers on the other side, and an obstacle on our side. Format: content/DRIVES.md
ID: roadworks
T: Vegarbeid || Road works
D: Vegarbeid på landevegen: skilt, en lavere fartsgrense, et stengt felt og en hindring på vår side. || Road works on a country road: signs, a speed limit, a closed lane and an obstacle on our side.
W: day
L: 1120

@0 road rural
@0 speed 80

# 1. The road works sign and a temporary 50 km/h limit
@150 sign right 110
@125 ask sign-110
@200 sign right 362
@185 speed 50

# 2. Our lane is closed and a sign gives oncoming traffic priority. A flashing amber lamp marks the barrier.
@232 sign right 212
@260 works to=400 side=right taper=20
@210 ask sign-212
@238 car colour=5 face=front : -1.75,340 | 14s -1.75,100
@242 stop 6
@247 steer -1.3 len=15
@405 steer 1.75 len=20

# 3. The end of the works and of all limits
@440 sign right 364
@445 speed 80

# 4. Works on the other side of the road: a worker near the lane
@640 sign right 110
@618 ask ss-03
@650 works to=760 side=left taper=20
@700 truck colour=6 beacon always face=front : -2.0,712
@680 pedestrian colour=5 always face=right : -0.9,690
@665 ask pl-29
@630 speed 50
@780 speed 80

# 5. An obstacle on our side of the narrow road, and a bus coming towards us
@950 car colour=0 always : 1.9,950
@905 bus face=front : -1.75,1050 | 16s -1.75,770
@928 stop 1
@928.3 ask rw-12
@928.6 stop 5
@932 steer -1.2 len=12
@958 steer 1.75 len=15
