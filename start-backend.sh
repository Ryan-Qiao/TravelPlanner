#!/bin/bash

# 启动后端服务（使用 8081 端口）
cd backend
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

