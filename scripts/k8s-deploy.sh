#!/usr/bin/env bash
set -euo pipefail
kubectl apply -f k8s/namespace.yaml
kubectl apply -n acme -f k8s/postgres/
kubectl apply -n acme -f k8s/backend/
kubectl apply -n acme -f k8s/frontend/
kubectl apply -n acme -f k8s/ingress/
kubectl apply -n acme -f k8s/backend/hpa.yaml
kubectl rollout status deployment/acme-backend -n acme --timeout=180s
kubectl rollout status deployment/acme-frontend -n acme --timeout=180s
