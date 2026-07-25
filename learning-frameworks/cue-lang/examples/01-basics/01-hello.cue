// Every valid JSON file is a valid CUE file.
// Notice: no {} at the top level, field names unquoted, // comments allowed.

apiVersion: "v1"
kind:       "Pod"
metadata: {
	name:      "web"
	namespace: "default"
}
spec: {
	containers: [{
		name:  "nginx"
		image: "nginx:1.25"
	}]
}

// Run from this folder:
//   cue eval   01-hello.cue                 # print evaluated value
//   cue export 01-hello.cue --out yaml      # export as YAML
//   cue export 01-hello.cue --out json      # export as JSON
