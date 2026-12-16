# HTML guide → project implementation map

| Guide concept | Implementation layer / class |
|---|---|
| User document and Boolean active field | `model/User.java` |
| Request document and embedded snapshots/SLA/decision/history | `model/ApprovalRequest.java` |
| Role/status/priority/category enums | `model/enums/` |
| Registration/login/user/request DTOs | `dto/auth/`, `dto/user/`, `dto/request/` |
| Generic page + standard success/error envelope | `dto/common/` |
| Persistence mapping → safe response objects | `mapper/DtoMapper.java` |
| MongoDB access | `repository/UserRepository.java`, `repository/RequestRepository.java` |
| Registration, user profile and workflow rules | `service/AuthService.java`, `UserService.java`, `RequestService.java`, `RequestNumberService.java` |
| REST endpoints | `controller/AuthController.java`, `UserController.java`, `RequestController.java` |
| JWT principal, token service, request filter, password encoder | `security/` |
| HttpOnly cookie CSRF endpoint and cookie lifecycle | `controller/AuthController.java` and `security/SecurityConfig.java` (cookie variant) |
| Shared exception-to-HTTP mapping | `exception/GlobalExceptionHandler.java` and exception types |

## Explicit implementation boundaries
- The two root MongoDB documents are only `users` and `requests`; nested request values are embedded.
- `createdBy` and reviewer identity come from the authenticated principal or server-side user lookup, not client-supplied IDs on create/decision requests.
- Request numbers use UUID-based uniqueness with a unique index, not a third counter collection.
- The guide's lifecycle actions (submit, approve, reject, escalate, close, archive, soft-delete) are implemented in `RequestService`; controllers only bind HTTP inputs.
- List filtering and pagination currently load the collection and page in Java for readability. For production-sized data, move filtering and pagination into MongoTemplate/repository queries.
- `activeRequestCount` is represented in the user model and DTO but not auto-adjusted by lifecycle transitions. Its business meaning must be confirmed against the source data before adding counter mutations.
