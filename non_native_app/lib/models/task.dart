import 'package:uuid/uuid.dart';

class Task {
  final String id;
  final String title;
  final String? description;
  final String? dueDate;
  final String priority; // "Low", "Medium", "High", "Urgent"
  final String status;   // "To-Do", "In Progress", "Blocked", "Completed"
  final bool remindMe;

  Task({
    String? id,
    required this.title,
    this.description,
    this.dueDate,
    this.priority = 'Medium',
    this.status = 'To-Do',
    this.remindMe = true,
  }) : id = id ?? const Uuid().v4();

  Task copyWith({
    String? title,
    String? description,
    String? dueDate,
    String? priority,
    String? status,
    bool? remindMe,
  }) {
    return Task(
      id: id,
      title: title ?? this.title,
      description: description ?? this.description,
      dueDate: dueDate ?? this.dueDate,
      priority: priority ?? this.priority,
      status: status ?? this.status,
      remindMe: remindMe ?? this.remindMe,
    );
  }
}