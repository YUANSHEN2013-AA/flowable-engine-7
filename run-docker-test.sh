#!/bin/bash
set -e

echo "Building Docker test image..."
docker build -t flowable-max-job-age-test -f Dockerfile.test .

echo "Running tests in Docker container..."
docker run --rm flowable-max-job-age-test