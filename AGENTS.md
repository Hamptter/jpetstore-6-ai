# Local secret privacy

The user requests that agents never read, inspect, print, hash, copy, or upload the project .env file after its creation. Do not execute start-local.ps1 or start-local.cmd as an agent, since these read .env. The user runs these launchers locally. Test configuration with separate dummy fixtures only. Do not include .env in archives or commits.
