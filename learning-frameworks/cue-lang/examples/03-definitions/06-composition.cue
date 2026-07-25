// Small reusable K8s-flavored Pod schema, composed of smaller definitions.
// This ties together everything from Module 3:
//   - definitions (#Foo, closed)
//   - pattern constraints ([string]: string)
//   - reference (metadata: #Meta)
//   - list constraints ([#Container, ...#Container])
//   - defaults (*"TCP" | ...)

#Name: string & =~"^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$"

#ContainerPort: {
	containerPort: int & >=1 & <=65535
	name?:         #Name
	protocol:      *"TCP" | "UDP" | "SCTP"
}

#Container: {
	name:   #Name
	image:  string
	ports?: [...#ContainerPort]
	env?: [...{
		name:  string & =~"^[A-Z_][A-Z0-9_]*$"
		value: string
	}]
}

#PodSpec: {
	restartPolicy: *"Always" | "OnFailure" | "Never"
	containers:    [#Container, ...#Container]   // at least one
}

#Pod: {
	apiVersion: "v1"
	kind:       "Pod"
	metadata: {
		name:       #Name
		namespace?: #Name
		labels?: [string]: string
	}
	spec: #PodSpec
}

// A concrete Pod using the schema
myPod: #Pod & {
	metadata: {
		name: "web"
		labels: {app: "web", tier: "frontend"}
	}
	spec: containers: [{
		name:  "nginx"
		image: "nginx:1.25"
		ports: [{containerPort: 80}]
	}]
}

// Run:
//   cue eval             06-composition.cue        # #* are hidden
//   cue export -e myPod  06-composition.cue --out yaml
//
// Notice `restartPolicy: Always` and `protocol: TCP` come from defaults.
