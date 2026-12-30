# Jenkins + les outils du pipeline : client Docker, Trivy, AWS CLI
# Versions fixees : on sait exactement ce qui tourne dans la CI
FROM jenkins/jenkins:2.580.3-lts-jdk21
USER root
COPY --from=docker:29-cli /usr/local/bin/docker /usr/local/bin/docker
COPY --from=docker:29-cli /usr/local/libexec/docker/cli-plugins/ /usr/local/libexec/docker/cli-plugins/
COPY --from=aquasec/trivy:0.77.0 /usr/local/bin/trivy /usr/local/bin/trivy
COPY --from=amazon/aws-cli:2.44.11 /usr/local/aws-cli /usr/local/aws-cli
RUN ln -s /usr/local/aws-cli/v2/current/bin/aws /usr/local/bin/aws
USER jenkins
