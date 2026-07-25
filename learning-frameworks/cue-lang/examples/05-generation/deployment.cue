// Generate a Kubernetes Deployment manifest from a compact CUE description.
// Demonstrates the idiomatic DRY pattern: a HIDDEN field (starts with _)
// that is referenced from multiple places, so labels/selectors stay in sync.

package app

#Deployment: {
	// _labels is a HIDDEN field: it is used internally but is NOT emitted
	// in cue export output. It's how you share a value across the struct.
	_labels: [string]: string

	apiVersion: "apps/v1"
	kind:       "Deployment"
	metadata: {
		name:      string
		namespace: *"default" | string
		labels:    _labels
	}
	spec: {
		replicas: int & >=1 | *1
		selector: matchLabels: _labels          // stays in sync with metadata.labels
		template: {
			metadata: labels: _labels            // and the pod template's labels
			spec: containers: [...{
				name:  string
				image: string
				ports?: [...{
					containerPort: int & >=1 & <=65535
				}]
			}]
		}
	}
}

// Concrete deployment: define _labels ONCE, and the schema wires it into
// metadata.labels, spec.selector.matchLabels, and spec.template.metadata.labels.
web: #Deployment & {
	_labels: {app: "web", tier: "frontend"}
	metadata: name: "web"
	spec: {
		replicas: 3
		template: spec: containers: [{
			name:  "web"
			image: "nginx:1.25"
			ports: [{containerPort: 80}]
		}]
	}
}

// Run from this folder:
//   cue export -e web deployment.cue --out yaml
//
// Notice:
//   - _labels does NOT appear in the emitted YAML (hidden field).
//   - The same map is written into all three label locations.
//   - namespace: "default" and replicas already have sensible defaults.
