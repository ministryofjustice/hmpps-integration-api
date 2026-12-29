#!/bin/bash
table_name="legacy_offender_event"

awslocal dynamodb create-table \
  --region eu-west-2 \
  --table-name "$table_name" \
  --attribute-definitions AttributeName=pk,AttributeType=S AttributeName=prison_id,AttributeType=S AttributeName=last_updated,AttributeType=S \
  --key-schema AttributeName=pk,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST \
  --global-secondary-indexes '[
        {
            "IndexName": "offender_event_prison_id_index",
            "KeySchema": [
                {"AttributeName": "prison_id", "KeyType": "HASH"}
            ],
            "Projection": {
                "ProjectionType": "ALL"
            }
        },
        {
            "IndexName": "offender_event_last_updated_index",
            "KeySchema": [
                {"AttributeName": "prison_id", "KeyType": "HASH"},
                {"AttributeName": "last_updated", "KeyType": "RANGE"}
            ],
            "Projection": {
                "ProjectionType": "ALL"
            }
        }
    ]' &&  \
awslocal dynamodb wait table-exists \
    --region eu-west-2 \
    --table-name "$table_name" && \
awslocal dynamodb update-time-to-live \
    --region eu-west-2 \
    --table-name "$table_name" \
    --time-to-live-specification "Enabled=true,AttributeName=ttl"

echo "DynamoDB table '$table_name' created successfully'"
echo "Executed init-dynamodb-table.sh"
