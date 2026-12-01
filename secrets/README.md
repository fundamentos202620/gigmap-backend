# Firebase service account for notifications-service.
#
# Place the JSON file in this directory as:
#   secrets/firebase-service-account.json
#
# Docker Compose mounts this directory at /etc/secrets inside the container and
# notifications-service reads /etc/secrets/firebase-service-account.json.
# The file is git-ignored and must never be committed.
#
# If the file is absent, the service starts and skips push delivery.
