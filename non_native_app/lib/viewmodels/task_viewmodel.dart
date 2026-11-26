import 'package:flutter/foundation.dart';
import '../models/task.dart';
import '../repositories/task_repository.dart';

sealed class TaskListItem {}

class HeaderItem extends TaskListItem {
  final String title;
  final int count;
  final bool showWipeButton;

  HeaderItem({
    required this.title,
    required this.count,
    this.showWipeButton = false,
  });
}

class TaskRowItem extends TaskListItem {
  final Task task;
  TaskRowItem(this.task);
}

class TaskViewModel extends ChangeNotifier {
  final TaskRepository _repository;
  List<Task> _tasks = [];

  TaskViewModel(this._repository) {
    loadTasks();
  }

  Future<void> loadTasks() async {
    _tasks = List.from(await _repository.getAllTasks());
    notifyListeners();
  }

  List<TaskListItem> get displayItems {
    final items = <TaskListItem>[];

    final todoTasks = _tasks.where((t) => t.status != 'Completed').toList();
    final completedTasks = _tasks.where((t) => t.status == 'Completed').toList();

    if (todoTasks.isNotEmpty) {
      items.add(HeaderItem(title: 'To-Do', count: todoTasks.length));
      for (final task in todoTasks) {
        items.add(TaskRowItem(task));
      }
    }

    if (completedTasks.isNotEmpty) {
      items.add(
        HeaderItem(
          title: 'Completed Tasks',
          count: completedTasks.length,
          showWipeButton: true,
        ),
      );
      for (final task in completedTasks) {
        items.add(TaskRowItem(task));
      }
    }

    return List.unmodifiable(items);
  }

  // --- CRUD OPERATIONS ---

  Future<void> addTask(Task task) async {
    await _repository.addTask(task);
    _tasks.add(task);
    notifyListeners();
  }

  Future<void> updateTask(Task updatedTask) async {
    await _repository.updateTask(updatedTask);
    final index = _tasks.indexWhere((t) => t.id == updatedTask.id);
    if (index != -1) {
      _tasks[index] = updatedTask;
      notifyListeners();
    } else {
      debugPrint('TaskViewModel: Task not found with id ${updatedTask.id}');
    }
  }

  Future<void> deleteTask(String taskId) async {
    await _repository.deleteTask(taskId);
    _tasks.removeWhere((t) => t.id == taskId);
    notifyListeners();
  }

  Future<void> wipeCompletedTasks() async {
    await _repository.wipeCompletedTasks();
    _tasks.removeWhere((t) => t.status == 'Completed');
    notifyListeners();
  }

  Future<void> toggleTaskStatus(String taskId) async {
    final index = _tasks.indexWhere((t) => t.id == taskId);
    if (index != -1) {
      final task = _tasks[index];
      final newStatus = task.status == 'Completed' ? 'To-Do' : 'Completed';
      final updated = task.copyWith(status: newStatus);

      await _repository.updateTask(updated);
      _tasks[index] = updated;
      notifyListeners();
    } else {
      debugPrint('TaskViewModel: Task not found with id $taskId');
    }
  }
}