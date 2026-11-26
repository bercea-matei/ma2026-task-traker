import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'repositories/in_memory_task_repository.dart';
import 'screens/task_list_screen.dart';
import 'viewmodels/task_viewmodel.dart';

void main() {
  runApp(
    ChangeNotifierProvider(
      create: (_) => TaskViewModel(InMemoryTaskRepository()),
      child: const TaskTrackerApp(),
    ),
  );
}

class TaskTrackerApp extends StatelessWidget {
  const TaskTrackerApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Task Tracker',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        colorSchemeSeed: const Color(0xFF2563EB),
      ),
      home: const TaskListScreen(),
    );
  }
}