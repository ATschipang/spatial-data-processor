# KomMonitor DataManagement REST API

This projects implements a REST API that provides functions to process spatial data within the KomMonitor stack.

## Overview
The <b>KomMonitor Spatial Data Processor API</b> is a REST API that provides different processes for spatial data as well
as KomMonitor related datasets.

## Dependencies to other KomMonitor Components
KomMonitor Spatial Data Processor API
- a running instance of the KomMointor Data Management API
- a connection to a running **Keycloak** server
- a Shapefile that provides residential areas. It is required for jobs that use the `residential_areas` weighting.
  Set its path with `kommonitor.processor.residential-area-data.shape.filepath`
  (environment variable `KOMMONITOR_PROCESSOR_RESIDENTIALAREADATA_SHAPE_FILEPATH`).

## Installation / Building Information
Being a Maven project, installation and building of the service is as simple as calling ```mvn clean install``` or
```mvn clean package```. Even Docker images can be acquired with ease, as described below. However, depending on your
environment configuration aspects have to be adjusted first.

## User Guide
TBD

## Quick Links And Further Information on KomMonitor
- [DockerHub repositories of KomMonitor Stack](https://hub.docker.com/orgs/kommonitor/repositories)
- [Github Repositories of KomMonitor Stack](https://github.com/KomMonitor)
- [Github Wiki for KomMonitor Guidance and central Documentation](https://github.com/KomMonitor/KomMonitor-Docs/wiki)
- [Technical Guidance](https://github.com/KomMonitor/KomMonitor-Docs/wiki/Technische-Dokumentation) and [Deployment Information](https://github.com/KomMonitor/KomMonitor-Docs/wiki/Setup-Guide) for complete KomMonitor stack on Github Wiki
- [KomMonitor Website](https://kommonitor.de/)

## Contact
|           Name            |             Organization              |                  Mail                  |
|:-------------------------:|:-------------------------------------:|:--------------------------------------:|
|      Sebastian Drost      |             52°North GmbH             |          s.drost@52north.org           |
| Christian Danowski-Buhren | Bochum University of Applied Sciences | christian.danowski-buhren@hs-bochum.de |

## Credits and Contributing Organizations
- 52°North GmbH, Münster
- Department of Geodesy, Bochum University of Applied Sciences
- Gesellschaft für innovative Beschäftigungsförderung mbH, NRW