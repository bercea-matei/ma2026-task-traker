import 'package:flutter/material.dart';
import '../models/task.dart';

class TaskCard extends StatelessWidget {
  final Task task;
  final VoidCallback onTap;
  final VoidCallback onToggleStatus;
  final VoidCallback onDelete;

  const TaskCard({
    super.key,
    required this.task,
    required this.onTap,
    required this.onToggleStatus,
    required this.onDelete,
  });

  @override
  Widget build(BuildContext context) {
    final bool isCompleted = task.status == 'Completed';

    final Color cardBg = isCompleted ? const Color(0xFFF1F5F9) : Colors.white;
    final Color titleColor = isCompleted ? const Color(0xFF94A3B8) : const Color(0xFF0F172A);

    final (Color badgeBg, Color badgeText) = _getPriorityColors(task.priority, isCompleted);

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 5),
      child: Material(
        color: cardBg,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(12),
          side: const BorderSide(color: Color(0xFFE2E8F0), width: 1),
        ),
        child: InkWell(
          borderRadius: BorderRadius.circular(12),
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.fromLTRB(4, 10, 12, 10),
            child: Row(
              children: [
                Checkbox(
                  value: isCompleted,
                  onChanged: (_) => onToggleStatus(),
                  activeColor: const Color(0xFF2563EB),
                  checkColor: Colors.white,
                  side: const BorderSide(color: Color(0xFF2563EB), width: 1.8),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(4),
                  ),
                ),

                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          Expanded(
                            child: Text(
                              task.title,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: TextStyle(
                                fontSize: 15,
                                fontWeight: FontWeight.w600,
                                color: titleColor,
                                decoration: isCompleted
                                    ? TextDecoration.lineThrough
                                    : TextDecoration.none,
                              ),
                            ),
                          ),
                          IconButton(
                            icon: const Icon(Icons.delete_outline, size: 20),
                            color: const Color(0xFF94A3B8),
                            padding: EdgeInsets.zero,
                            constraints: const BoxConstraints(minWidth: 32, minHeight: 32),
                            onPressed: onDelete,
                          ),
                        ],
                      ),

                      const SizedBox(height: 4),

                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          Container(
                            padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 3),
                            decoration: BoxDecoration(
                              color: badgeBg,
                              borderRadius: BorderRadius.circular(999),
                            ),
                            child: Text(
                              '${task.priority} Priority',
                              style: TextStyle(
                                fontSize: 11,
                                fontWeight: FontWeight.w600,
                                color: badgeText,
                              ),
                            ),
                          ),
                          Text(
                            task.dueDate ?? 'No deadline',
                            style: const TextStyle(
                              fontSize: 12,
                              color: Color(0xFF64748B),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  (Color, Color) _getPriorityColors(String priority, bool isCompleted) {
    if (isCompleted) {
      return (const Color(0xFFE2E8F0), const Color(0xFF64748B));
    }
    return switch (priority.toLowerCase()) {
      'urgent' => (const Color(0xFFFEE2E2), const Color(0xFFDC2626)),
      'high'   => (const Color(0xFFFFEDD5), const Color(0xFFD97706)),
      'medium' => (const Color(0xFFFEF3C7), const Color(0xFFB45309)),
      'low'    => (const Color(0xFFE2E8F0), const Color(0xFF475569)),
      _        => (const Color(0xFFF1F5F9), const Color(0xFF64748B)),
    };
  }
}