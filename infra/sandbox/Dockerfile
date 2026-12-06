FROM mcr.microsoft.com/powershell:7.5-ubuntu-24.04

RUN mkdir -p /workspace /job /tmp/personal-agent \
    && chmod 1777 /tmp

WORKDIR /workspace

ENTRYPOINT ["pwsh"]
