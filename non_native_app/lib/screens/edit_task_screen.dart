import 'package:flutter/material.dart';
import '../models/task.dart';

class EditTaskScreen extends StatefulWidget {
  final Task task;

  const EditTaskScreen({super.key, required this.task});

  @override
  State<EditTaskScreen> createState() => _EditTaskScreenState();
}

class _EditTaskScreenState extends State<EditTaskScreen> {
  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _titleController;
  late final TextEditingController _descController;

  late String _selectedDate;
  late String _selectedTime;
  late String _selectedPriority;
  late String _selectedStatus;
  late bool _remindMe;

  @override
  void initState() {
    super.initState();
    _titleController = TextEditingController(text: widget.task.title);
    _descController = TextEditingController(text: widget.task.description ?? '');
    _selectedPriority = widget.task.priority;
    _selectedStatus = widget.task.status;
    _remindMe = widget.task.remindMe;

    _parseExistingDateTime(widget.task.dueDate);
  }

  void _parseExistingDateTime(String? dueDate) {
    final raw = (dueDate ?? '').replaceFirst('Due: ', '').trim();
    final parts = raw.split(',').map((s) => s.trim()).toList();
    if (parts.length >= 3) {
      _selectedDate = '${parts[0]}, ${parts[1]}';
      _selectedTime = parts[2];
    } else if (parts.length == 2) {
      _selectedDate = parts[0];
      _selectedTime = parts[1];
    } else {
      _selectedDate = _formatDate(DateTime.now());
      _selectedTime = '5:00 PM';
    }
  }

  @override
  void dispose() {
    _titleController.dispose();
    _descController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.white,
      appBar: AppBar(
        backgroundColor: Colors.white,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        leading: IconButton(
          icon: const Icon(Icons.arrow_back, color: Color(0xFF0F172A)),
          onPressed: () => Navigator.pop(context),
        ),
        title: const Text(
          'Edit Task',
          style: TextStyle(
            color: Color(0xFF0F172A),
            fontSize: 20,
            fontWeight: FontWeight.bold,
          ),
        ),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.fromLTRB(20, 8, 20, 24),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Task Name
              const _FieldLabel('Task name'),
              TextFormField(
                controller: _titleController,
                textCapitalization: TextCapitalization.sentences,
                decoration: _inputDecoration('e.g. Develop API endpoints'),
                validator: (value) {
                  if (value == null || value.trim().isEmpty) {
                    return 'Task name cannot be empty';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),

              // Description
              const _FieldLabel('Description'),
              TextFormField(
                controller: _descController,
                maxLines: 3,
                textCapitalization: TextCapitalization.sentences,
                decoration: _inputDecoration('Add notes or instructions...'),
              ),
              const SizedBox(height: 16),

              // Due Date & Time Row
              Row(
                children: [
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const _FieldLabel('Due date'),
                        _PickerCard(
                          text: _selectedDate,
                          icon: Icons.calendar_today_outlined,
                          onTap: _pickDate,
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const _FieldLabel('Due time'),
                        _PickerCard(
                          text: _selectedTime,
                          icon: Icons.access_time,
                          onTap: _pickTime,
                        ),
                      ],
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 18),

              // Priority Chips
              const _FieldLabel('Priority'),
              Wrap(
                spacing: 8,
                children: ['Low', 'Medium', 'High', 'Urgent'].map((p) {
                  return _buildStyledChip(
                    label: p,
                    isSelected: _selectedPriority == p,
                    colors: _priorityColors(p),
                    onTap: () => setState(() => _selectedPriority = p),
                  );
                }).toList(),
              ),
              const SizedBox(height: 16),

              // State Chips
              const _FieldLabel('State'),
              Wrap(
                spacing: 8,
                runSpacing: 4,
                children: ['To-Do', 'In Progress', 'Blocked', 'Completed'].map((s) {
                  return _buildStyledChip(
                    label: s,
                    isSelected: _selectedStatus == s,
                    colors: _statusColors(s),
                    onTap: () => setState(() => _selectedStatus = s),
                  );
                }).toList(),
              ),
              const SizedBox(height: 20),

              // Remind Me Switch Card
              Container(
                decoration: BoxDecoration(
                  border: Border.all(color: const Color(0xFFCBD5E1)),
                  borderRadius: BorderRadius.circular(12),
                ),
                child: SwitchListTile(
                  secondary: const Icon(Icons.notifications_none, color: Color(0xFF64748B)),
                  title: const Text(
                    'Remind me',
                    style: TextStyle(
                      fontSize: 15,
                      fontWeight: FontWeight.w600,
                      color: Color(0xFF0F172A),
                    ),
                  ),
                  value: _remindMe,
                  activeColor: Colors.white,
                  activeTrackColor: const Color(0xFF2563EB),
                  inactiveThumbColor: const Color(0xFF94A3B8),
                  inactiveTrackColor: const Color(0xFFE2E8F0),
                  onChanged: (val) => setState(() => _remindMe = val),
                ),
              ),
              const SizedBox(height: 28),

              SizedBox(
                width: double.infinity,
                height: 52,
                child: ElevatedButton(
                  style: ElevatedButton.styleFrom(
                    backgroundColor: const Color(0xFF2563EB),
                    foregroundColor: Colors.white,
                    elevation: 0,
                    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                  ),
                  onPressed: _submitForm,
                  child: const Text(
                    'Update Task',
                    style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _submitForm() {
    if (!_formKey.currentState!.validate()) return;

    final desc = _descController.text.trim();
    final updatedTask = Task(
      id: widget.task.id,
      title: _titleController.text.trim(),
      description: desc.isEmpty ? null : desc,
      dueDate: 'Due: $_selectedDate, $_selectedTime',
      priority: _selectedPriority,
      status: _selectedStatus,
      remindMe: _remindMe,
    );

    Navigator.pop(context, updatedTask);
  }

  Future<void> _pickDate() async {
    final picked = await showDatePicker(
      context: context,
      initialDate: DateTime.now(),
      firstDate: DateTime(2020),
      lastDate: DateTime(2035),
    );
    if (picked != null) {
      setState(() => _selectedDate = _formatDate(picked));
    }
  }

  Future<void> _pickTime() async {
    final picked = await showTimePicker(
      context: context,
      initialTime: TimeOfDay.now(),
    );
    if (picked != null) {
      setState(() => _selectedTime = _formatTime(picked));
    }
  }

  String _formatDate(DateTime date) {
    const months = [
      'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun',
      'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'
    ];
    return '${months[date.month - 1]} ${date.day}, ${date.year}';
  }

  String _formatTime(TimeOfDay time) {
    final hour = time.hourOfPeriod == 0 ? 12 : time.hourOfPeriod;
    final minute = time.minute.toString().padLeft(2, '0');
    final period = time.period == DayPeriod.am ? 'AM' : 'PM';
    return '$hour:$minute $period';
  }

  InputDecoration _inputDecoration(String hint) {
    return InputDecoration(
      hintText: hint,
      hintStyle: const TextStyle(color: Color(0xFF94A3B8), fontSize: 15),
      contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Color(0xFFCBD5E1)),
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Color(0xFF2563EB), width: 1.5),
      ),
      errorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Color(0xFFDC2626)),
      ),
      focusedErrorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Color(0xFFDC2626), width: 1.5),
      ),
    );
  }

  Widget _buildStyledChip({
    required String label,
    required bool isSelected,
    required (Color, Color) colors,
    required VoidCallback onTap,
  }) {
    final (bg, text) = colors;
    return ChoiceChip(
      label: Text(label),
      selected: isSelected,
      showCheckmark: false,
      onSelected: (_) => onTap(),
      selectedColor: bg,
      backgroundColor: Colors.white,
      labelStyle: TextStyle(
        color: isSelected ? text : const Color(0xFF64748B),
        fontWeight: FontWeight.w600,
        fontSize: 13,
      ),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(999),
        side: BorderSide(
          color: isSelected ? Colors.transparent : const Color(0xFFCBD5E1),
        ),
      ),
    );
  }

  (Color, Color) _priorityColors(String p) => switch (p) {
    'Urgent' => (const Color(0xFFFEE2E2), const Color(0xFFDC2626)),
    'High'   => (const Color(0xFFFFEDD5), const Color(0xFFD97706)),
    'Medium' => (const Color(0xFFFEF3C7), const Color(0xFFB45309)),
    _        => (const Color(0xFFE2E8F0), const Color(0xFF475569)),
  };

  (Color, Color) _statusColors(String s) => switch (s) {
    'To-Do'       => (const Color(0xFFDBEAFE), const Color(0xFF1D4ED8)),
    'In Progress' => (const Color(0xFFE0F2FE), const Color(0xFF0369A1)),
    'Blocked'     => (const Color(0xFFFFE4E6), const Color(0xFFE11D48)),
    'Completed'   => (const Color(0xFFDCFCE7), const Color(0xFF15803D)),
    _             => (const Color(0xFFF1F5F9), const Color(0xFF475569)),
  };
}

class _FieldLabel extends StatelessWidget {
  final String text;
  const _FieldLabel(this.text);

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Text(
        text,
        style: const TextStyle(
          fontSize: 14,
          fontWeight: FontWeight.w600,
          color: Color(0xFF334155),
        ),
      ),
    );
  }
}

class _PickerCard extends StatelessWidget {
  final String text;
  final IconData icon;
  final VoidCallback onTap;

  const _PickerCard({
    required this.text,
    required this.icon,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return InkWell(
      borderRadius: BorderRadius.circular(12),
      onTap: onTap,
      child: Container(
        height: 48,
        padding: const EdgeInsets.symmetric(horizontal: 14),
        decoration: BoxDecoration(
          border: Border.all(color: const Color(0xFFCBD5E1)),
          borderRadius: BorderRadius.circular(12),
        ),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(text, style: const TextStyle(fontSize: 14, color: Color(0xFF0F172A))),
            Icon(icon, size: 18, color: const Color(0xFF64748B)),
          ],
        ),
      ),
    );
  }
}