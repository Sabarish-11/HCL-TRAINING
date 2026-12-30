# Basic Production Monitoring Checklist

## Availability

- Monitor `/actuator/health` with an external uptime probe.
- Confirm at least one application instance is healthy and receiving traffic.
- Alert if health is unavailable for more than 1 minute or if uptime success falls below 99.9%.
- Include DNS, load balancer, and application health; do not rely only on process status.

## Latency

- Track p50 and p95 response time for `/api/students`.
- Establish a baseline under normal traffic.
- Investigate p95 values above 1 second or sustained two-minute regressions.
- Correlate slow traces or requests using `X-Correlation-ID`.

## Error Rate

- Count `4xx` and `5xx` responses separately.
- Alert if `5xx` exceeds 1% of requests for 5 minutes.
- Investigate repeated validation `WARN` logs to identify client integration or contract problems.
- Review `ERROR` log volume and count each underlying exception once; avoid treating duplicate logs as separate incidents.

## CPU

- Monitor process and host CPU.
- Alert on sustained CPU above 80% for 5–10 minutes.
- Check thread pools and unexpected retry loops if CPU rises with low traffic.

## Memory

- Monitor heap and process memory trends.
- Alert on heap usage above 85% or increasing usage without recovery.
- Capture heap metrics and restart only according to an approved runbook.
- Watch for repeated full-GC or out-of-memory events.

## Disk

- Alert when disk usage exceeds 80% warning and 90% critical.
- Monitor application logs and temp directories for growth.
- Rotate logs, preserve required audit evidence, and retain disk usage for investigation.

## Database / Repository Health

- For this in-memory example, monitor repository operations and request success indirectly.
- In a database deployment, monitor connection pool usage, query latency, connection failures, and data-source health.
- Alert when the database cannot establish connections or pool utilization remains above 85%.

## Security and Privacy

- Confirm logs do not contain passwords, authorization headers, tokens, secrets, or full request bodies.
- Review retention and access controls for logs and monitoring dashboards.
- Use correlation IDs for diagnostic tracing, not as an authorization mechanism.

## Review Rhythm

- Review this checklist after deployment, incidents, dependency upgrades, and major traffic changes.
- Record alert thresholds, baseline values, runbook links, and on-call ownership.
