class_name Solver extends Node


## Converts a duration into a scaled duration based on the current time scale.
func time(duration: float) -> float:
	if TimeSettings.time_scale == TimeSettings.MAX_TIME_SCALE:
		return 0.0
	
	return duration / TimeSettings.time_scale


## Converts a duration into a scaled duration based on the current time scale,
## but only if the scaled duration is less than the provided duration.
func time_max(duration: float) -> float:
	if TimeSettings.time_scale == TimeSettings.MAX_TIME_SCALE:
		return 0.0
	
	return minf(duration, time(duration))


## Waits a fixed duration, regardless of the time scale.
func wait_fixed(duration: float) -> void:
	if duration > 0:
		await get_tree().create_timer(duration).timeout


## Waits up to a given duration. Will never wait longer than the provided
## duration, but may wait less time depending on the time scale.
func wait_max(duration: float) -> void:
	if duration > 0:
		await wait_fixed(time_max(duration))


## Waits a given duration, adjusted based on the time scale.
func wait(duration: float) -> void:
	if TimeSettings.time_scale == INF:
		return
	
	await wait_fixed(time(duration))
