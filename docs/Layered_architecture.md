## Responsibilities per user story
| Story | Controller | Service | Repository |
|---|---|---|---|
| 1 Register | `AccountController.register` | `AuthService.register` | `UserRepository.findByUsername`, `nextId`, `save` |
| 2 Log in | `AccountController.login` | `AuthService.login` | `UserRepository.findByUsername` |
| 3 Log out | `AccountController.logout` | none (CLI session only) | none |
| 4 Create list | `ListController.create` | `ListService.createList` | `ListRepository.existsByUserIdAndName`, `nextId`, `save` |
| 5 View lists | `ListController.viewAll` | `ListService.getLists` | `ListRepository.findByUserId`, `TaskRepository.findByListId` |
| 6 Delete list | `ListController.delete` | `ListService.deleteList` | `ListRepository.findById`, `deleteById`, `TaskRepository.findByListId` |
| 7 Add task | `TaskController.add` | `TaskService.addTask` | `ListRepository.findById`, `TaskRepository.nextId`, `save` |
| 8 View tasks | `TaskController.viewList` | `TaskService.getTasks` | `ListRepository.findById`, `TaskRepository.findByListId` |
| 9 Edit task | `TaskController.edit` | `TaskService.getTask`, `editTask` | `TaskRepository.findById`, `save`, `ListRepository.findById` |
| 10 Change status | `TaskController.changeStatus` | `TaskService.toggleTask` | `TaskRepository.findById`, `save`, `ListRepository.findById` |
| 11 Delete task | `TaskController.delete` (asks confirmation) | `TaskService.getTask`, `deleteTask` | `TaskRepository.findById`, `deleteById`, `ListRepository.findById` |
| 12 Overdue tasks | `TaskController.viewOverdue` | `TaskService.overdue` | `ListRepository.findByUserId`, `TaskRepository.findByListId` |

## Repository contracts
| Operation | Input | Success | Empty / other result |
|---|---|---|---|
| `nextId` (all) | none | unused id | |
| `UserRepository.findByUsername` | username (case ignored) | the user | empty `Optional` |
| `UserRepository.save` | new user | stored user | duplicate: `RepositoryException` |
| `ListRepository.findById`, `TaskRepository.findById` | id | the object | empty `Optional` |
| `ListRepository.findByUserId` | user id | lists ordered by id | empty list |
| `ListRepository.existsByUserIdAndName` | user id, name | `true` | `false` |
| `TaskRepository.findByListId` | list id | tasks ordered by id | empty list |
| `save` (list, task) | object | inserted or replaced object | |
| `deleteById` (list, task) | id | object removed | unknown id: nothing happens |

An access failure is always a `RepositoryException`, never an empty result. The CLI shows it as "Data access failed".

## SOLID
- **S:** one controller and service per area; storage is separate from rules.
- **O:** a file or database repository can be added without changing a service.
- **L:** any implementation that keeps the contract above can replace the in-memory one.
- **I:** separate interfaces for users, lists, tasks and password hashing.
- **D:** services receive interfaces through their constructors.

## Architecture decision record
- **Problem:** in Part 2 one class holds the rules and the data maps.
- **Options:** keep it; layered monolith; microservices.
- **Choice:** layered monolith.
- **Consequences:** storage can change independently, at the cost of more classes and contracts. Microservices would add network errors and deployment work with no need for them here.
