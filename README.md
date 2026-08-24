# CloudProcure API Gateway

Central API routing component for the **ProcureFlow Enterprise Procurement System**, developed for the ITS 2130 - Enterprise Cloud Architecture final project.

## Submission Information

- **Student Name:** Thenuri Nethangi Nanayakkara
- **Student ID:** 241711017
- **Module:** ITS 2130 - Enterprise Cloud Architecture
- **GCP Project ID:** `procureflow-eca`
- **Primary Region:** `us-central1`

## Parent Repository

This repository is included as a Git submodule of the CloudProcure Platform super-repository:

https://github.com/thenurinethangi/cloudprocure-platform

## Live Application

https://procureflow-frontend-7vni4yihhq-uc.a.run.app

## Purpose

The API Gateway provides the main entry point for backend API traffic.

It routes requests to the appropriate service using Eureka service discovery.

## Routing

Main routes include:

```text
/api/procurement/**   -> PROCUREMENT-SERVICE

/api/suppliers/**     -> SUPPLIER-SERVICE

/api/catalog-items/** -> SUPPLIER-SERVICE

/api/orders/**        -> ORDER-SERVICE
