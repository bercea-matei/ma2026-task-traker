import '../models/task.dart';

abstract interface class TaskRepository {
  Future<List<Task>> getAllTasks();
  Future<void> addTask(Task task);
  Future<void> updateTask(Task updatedTask);
  Future<void> deleteTask(String taskId);
  Future<void> wipeCompletedTasks();
}