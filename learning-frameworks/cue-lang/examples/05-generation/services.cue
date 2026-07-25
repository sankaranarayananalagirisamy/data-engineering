// One CUE file, multiple emitted configs. The same schema:
//   - validates each service definition
//   - fills in defaults you didn't specify
//   - can be exported to YAML/JSON on demand

package app

// Reusable Service shape: schema + defaults in one place.
#Service: {
	name:     string & =~"^[a-z0-9-]{1,63}$"
	image:    string
	replicas: int & >=1 | *1
	port:     int & >=1 & <=65535 | *8080

	env?: [...{
		name:  string & =~"^[A-Z_][A-Z0-9_]*$"
		value: string
	}]

	resources: {
		cpu:    *"100m"  | string
		memory: *"128Mi" | string
	}
}

// Three concrete services using the same shape.
web: #Service & {
	name:     "web"
	image:    "nginx:1.25"
	replicas: 3
	port:     80
	env: [{name: "LOG_LEVEL", value: "info"}]
}

api: #Service & {
	name:     "api"
	image:    "myorg/api:2.1"
	port:     8080
	replicas: 5
	resources: {cpu: "500m", memory: "512Mi"}
}

// Everything unspecified comes from defaults.
worker: #Service & {
	name:  "worker"
	image: "myorg/worker:1.0"
}

// Run from this folder:
//   cue eval    services.cue
//   cue export -e web    services.cue --out yaml
//   cue export -e api    services.cue --out yaml
//   cue export -e worker services.cue --out yaml
