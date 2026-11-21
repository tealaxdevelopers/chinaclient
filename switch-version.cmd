@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0switch-version.ps1" %*
