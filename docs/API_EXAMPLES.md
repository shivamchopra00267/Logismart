# API examples
```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/dashboard
curl -X POST http://localhost:8080/api/optimize
```
The optimize endpoint returns an `assignments` array and an `unallocated` array. For a full 1,800-row response, save output to a file:
```bash
curl -X POST http://localhost:8080/api/optimize -o optimization-result.json
```
