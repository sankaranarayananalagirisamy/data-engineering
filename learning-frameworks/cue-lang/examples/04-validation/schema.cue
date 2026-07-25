// Schema file — the shape `cue vet` will unify data files against.
// Point at this with:  cue vet -d '#Pod' pod.yaml schema.cue

package k8s

#Name: string & =~"^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$"

#ContainerPort: {
	containerPort: int & >=1 & <=65535
	protocol:      *"TCP" | "UDP" | "SCTP"
}

#Container: {
	name:   #Name
	image:  string
	ports?: [...#ContainerPort]
}

#Pod: {
	apiVersion: "v1"
	kind:       "Pod"
	metadata: {
		name:       #Name
		namespace?: #Name
		labels?: [string]: string
	}
	spec: containers: [#Container, ...#Container]  // at least one
}
