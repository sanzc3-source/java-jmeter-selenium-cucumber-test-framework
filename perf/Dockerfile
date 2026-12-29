# Apache JMeter in a container, so every machine runs the exact same version.

# Stage 1: download JMeter and prove the file is the real one
FROM eclipse-temurin@sha256:7b3f930567d8ba7b2abb76dda6a57a4ee8d626e561358e59913dd10a86284acf AS download
# Permanent home of official Apache releases
ADD https://archive.apache.org/dist/jmeter/binaries/apache-jmeter-5.6.3.tgz /tmp/jmeter.tgz
# Official SHA-512 fingerprint: the build stops here if the file does not match
RUN echo "5978a1a35edb5a7d428e270564ff49d2b1b257a65e17a759d259a9283fc17093e522fe46f474a043864aea6910683486340706d745fcdf3db1505fd71e689083  /tmp/jmeter.tgz" | sha512sum -c -
# Unpack into /opt
RUN tar -xzf /tmp/jmeter.tgz -C /opt

# Stage 2: the clean final image, without the downloaded archive
FROM eclipse-temurin@sha256:7b3f930567d8ba7b2abb76dda6a57a4ee8d626e561358e59913dd10a86284acf
# Copy only the unpacked JMeter
COPY --from=download /opt/apache-jmeter-5.6.3 /opt/jmeter
# Run as a normal user, not as root
RUN useradd --create-home --uid 1000 --non-unique jmeter
USER jmeter
WORKDIR /home/jmeter
# Running the container runs JMeter
ENTRYPOINT ["/opt/jmeter/bin/jmeter"]
