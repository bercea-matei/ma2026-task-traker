import '../models/task.dart';
import 'task_repository.dart';

class InMemoryTaskRepository implements TaskRepository {
  final List<Task> _tasks = [
    Task(
      title: 'Design new landing page',
      description: 'Create responsive layouts for desktop and mobile',
      dueDate: 'Due: Oct 29, 10:00 AM',
      priority: 'Medium',
      status: 'To-Do',
    ),
    Task(
      title: 'Review client feedback',
      description: 'Check email regarding the sprint 2 revisions',
      dueDate: 'Due: Oct 29, 3:00 PM',
      priority: 'High',
      status: 'To-Do',
    ),
    Task(
      title: 'Develop API endpoints',
      description: 'Setup user authentication and task CRUD routes',
      dueDate: 'Due: Oct 28, 5:00 PM',
      priority: 'Urgent',
      status: 'To-Do',
    ),
    Task(
      title: 'Prepare team meeting',
      description: 'Sync agenda and sprint backlog items',
      dueDate: 'Due: Oct 28, 11:00 AM',
      priority: 'Low',
      status: 'To-Do',
    ),
    Task(
      title: 'Finish quarterly expense report',
      description: 'Consolidate travel and subscription expenses',
      dueDate: 'Oct 28, 9:30 AM',
      priority: 'High',
      status: 'Completed',
    ),
    Task(
      title: 'Buy groceries for dinner',
      description: 'Milk, pasta, garlic, tomato sauce',
      dueDate: 'Oct 28, 8:00 AM',
      priority: 'Urgent',
      status: 'Completed',
    ),
  ];

  @override
  Future<List<Task>> getAllTasks() async {
    return List.unmodifiable(_tasks);
  }

  @override
  Future<void> addTask(Task task) async {
    _tasks.add(task);
  }

  @override
  Future<void> updateTask(Task updatedTask) async {
    final index = _tasks.indexWhere((t) => t.id == updatedTask.id);
    if (index != -1) {
      _tasks[index] = updatedTask;
    }
  }

  @override
  Future<void> deleteTask(String taskId) async {
    _tasks.removeWhere((t) => t.id == taskId);
  }

  @override
  Future<void> wipeCompletedTasks() async {
    _tasks.removeWhere((t) => t.status == 'Completed');
  }
}