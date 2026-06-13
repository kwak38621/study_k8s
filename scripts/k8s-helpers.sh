#!/usr/bin/env bash
# 자주 쓰는 kubectl 명령 모음. 필요 시 source 해서 사용.

# 모든 네임스페이스의 Pod 보기
alias kpa='kubectl get pods -A -o wide'

# 현재 컨텍스트/네임스페이스 확인
alias kctx='kubectl config get-contexts'
alias kns='kubectl config view --minify -o jsonpath="{..namespace}"'

# 리소스 한 번에 보기
alias kall='kubectl get all'

# Pod 로그 빠르게 (인자: pod 이름)
klog() { kubectl logs -f "$1"; }

# Pod 쉘 접속 (인자: pod 이름)
ksh() { kubectl exec -it "$1" -- /bin/sh; }

# 디렉토리 단위로 apply
kapply() { kubectl apply -f "$1"; }
kdel()   { kubectl delete -f "$1"; }
