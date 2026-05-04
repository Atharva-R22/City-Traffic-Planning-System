@echo off
echo ===================================================
echo Starting Apache Kafka (KRaft Mode)...
echo ===================================================
echo.
echo Please leave this window open while you work!
echo.

cd /d C:\Kafka\kafka_2.13-4.2.0
call bin\windows\kafka-server-start.bat config\server.properties

pause
