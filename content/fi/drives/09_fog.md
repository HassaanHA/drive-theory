# Finland - fog on a country road with road works: speed and lights in fog, the road works sign, a temporary limit
# with nobody working, a works lorry with a flashing light, a closed lane, and a parked car on our side.
# Format: content/DRIVES.md
ID: fog
T: Sumua ja tietyö || Dimma och vägarbete || Fog and road works
D: Sakea sumu maantiellä: nopeus ja valot, tietyö tilapäisellä nopeusrajoituksella ja pysäköity auto omalla puolella. || Tät dimma på landsvägen: hastighet och ljus, ett vägarbete med tillfällig hastighetsbegränsning och en parkerad bil på vår sida. || Thick fog on a country road: speed and lights, road works with a temporary limit, and a parked car on our side.
W: fog
L: 1200

@0 road rural
@0 speed 60

# 1. Thick fog.
@40 ask li-45

# 2. Road works ahead, with a temporary 50 km/h limit; nobody is working today.
@230 sign right A11
@212 ask sign-A11
@270 sign right C32
@252 ask sp-42
@258 speed 50

# 3. A works lorry with a flashing yellow light stands on the other side.
@380 truck colour=6 beacon always face=front : -2.0,392
@348 ask li-26

# 4. Our lane is closed: we wait for the oncoming car.
@480 works to=600 side=right taper=20
@458 car colour=5 face=front : -1.75,540 | 12s -1.75,330
@462 stop 6
@467 steer -1.3 len=15
@605 steer 1.75 len=20

# 5. The temporary limit ends.
@660 sign right C33
@642 ask sign-C33
@665 speed 60

# 6. A car parked on our side in the fog, and a car comes towards us.
@950 car colour=0 always : 1.9,950
@925 car colour=3 face=front : -1.75,1037 | 14s -1.75,760
@932 stop 1
@932.3 ask pl-14
@932.6 stop 5
@936 steer -1.2 len=12
@958 steer 1.75 len=15
