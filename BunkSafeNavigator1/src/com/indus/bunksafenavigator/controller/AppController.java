package com.indus.bunksafenavigator.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.indus.bunksafenavigator.model.AppData;
import com.indus.bunksafenavigator.model.BunkStatus;
import com.indus.bunksafenavigator.model.PlannerTask;
import com.indus.bunksafenavigator.model.PriorityLevel;
import com.indus.bunksafenavigator.model.SubjectDependency;
import com.indus.bunksafenavigator.model.SubjectRecord;
import com.indus.bunksafenavigator.model.SyllabusTopic;
import com.indus.bunksafenavigator.service.AttendanceAnalyticsService;
import com.indus.bunksafenavigator.service.ChartService;
import com.indus.bunksafenavigator.service.CsvStorageService;
import com.indus.bunksafenavigator.service.DemoDataFactory;
import com.indus.bunksafenavigator.service.PlannerService;
import com.indus.bunksafenavigator.service.StorageService;
import com.indus.bunksafenavigator.service.SyllabusService;
import com.indus.bunksafenavigator.util.DialogUtils;
import com.indus.bunksafenavigator.view.AttendancePanel;
import com.indus.bunksafenavigator.view.DashboardPanel;
import com.indus.bunksafenavigator.view.MainFrame;
import com.indus.bunksafenavigator.view.ManualDataDialog;
import com.indus.bunksafenavigator.view.PlannerPanel;
import com.indus.bunksafenavigator.view.SyllabusPanel;
import com.indus.bunksafenavigator.view.WelcomeFrame;

public class AppController {

    private enum SubjectSortMode {
        NONE,
        LOWEST_ATTENDANCE,
        PRIORITY
    }

    private final StorageService storageService;
    private final AttendanceAnalyticsService attendanceService;
    private final PlannerService plannerService;
    private final SyllabusService syllabusService;
    private final ChartService chartService;

    private AppData data;
    private WelcomeFrame welcomeFrame;
    private MainFrame mainFrame;

    private String selectedSubjectId;
    private String subjectQuery = "";
    private String syllabusQuery = "";
    private SubjectSortMode subjectSortMode = SubjectSortMode.NONE;

    public AppController() {
        this.storageService = new CsvStorageService();
        this.attendanceService = new AttendanceAnalyticsService();
        this.plannerService = new PlannerService();
        this.syllabusService = new SyllabusService();
        this.chartService = new ChartService();
        this.data = new AppData();
    }

    public void start() {
        this.data = loadOrCreateEmpty();
        this.welcomeFrame = new WelcomeFrame();
        this.welcomeFrame.bindController(this);
        this.welcomeFrame.setVisible(true);
    }

    public void onUseDemoData() {
        this.data = DemoDataFactory.createDemoData();
        saveData(false);
        openMainFrame();
    }

    public void onEnterManualData() {
        ManualDataDialog dialog = new ManualDataDialog(welcomeFrame);
        dialog.setSubjects(data.getSubjects());
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }

        AppData updated = data.copy();
        updated.setSubjects(dialog.getSubjects());
        if (updated.getSyllabusTopics().isEmpty()) {
            updated.setSyllabusTopics(DemoDataFactory.createStarterTopics(updated.getSubjects()));
        }
        if (updated.getDependencies().isEmpty()) {
            updated.setDependencies(DemoDataFactory.createStarterDependencies(updated.getSubjects()));
        }
        data = updated;
        saveData(false);
        openMainFrame();
    }

    public void onNavigateDashboard() {
        showSection(MainFrame.SECTION_DASHBOARD);
    }

    public void onNavigateAttendance() {
        showSection(MainFrame.SECTION_ATTENDANCE);
    }

    public void onNavigatePlanner() {
        showSection(MainFrame.SECTION_PLANNER);
    }

    public void onNavigateSyllabus() {
        showSection(MainFrame.SECTION_SYLLABUS);
    }

    public void onSaveRequested() {
        saveData(true);
    }

    public void onWindowClosing() {
        saveData(false);
    }

    public void onSubjectSearchChanged(String query) {
        this.subjectQuery = query == null ? "" : query.trim();
        refreshViews();
    }

    public void onSortByAttendance() {
        this.subjectSortMode = SubjectSortMode.LOWEST_ATTENDANCE;
        refreshViews();
    }

    public void onSortByPriority() {
        this.subjectSortMode = SubjectSortMode.PRIORITY;
        refreshViews();
    }

    public void onClearSubjectFilters() {
        this.subjectSortMode = SubjectSortMode.NONE;
        this.subjectQuery = "";
        if (mainFrame != null) {
            mainFrame.getAttendancePanel().setSearchText("");
        }
        refreshViews();
    }

    public void onSubjectSelected(String subjectId) {
        this.selectedSubjectId = subjectId;
        refreshViews();
    }

    public void onSaveSubject(String id, String name, int attendedClasses, int totalClasses, PriorityLevel priority) {
        if (isBlank(name)) {
            DialogUtils.showError(mainFrame, "Subject name is required.");
            return;
        }
        if (hasInvalidAttendanceValues(attendedClasses, totalClasses)) {
            DialogUtils.showError(mainFrame, "Attendance values must satisfy 0 <= attended <= total.");
            return;
        }

        String normalizedName = name.trim();
        SubjectRecord subjectWithSameName = findSubjectByName(normalizedName);
        if (subjectWithSameName != null && (id == null || !subjectWithSameName.getId().equals(id))) {
            DialogUtils.showError(mainFrame, "A subject with that name already exists.");
            return;
        }

        SubjectRecord existing = findSubjectById(id);
        if (existing == null) {
            SubjectRecord subject = new SubjectRecord(normalizedName, attendedClasses, totalClasses, priority);
            data.getSubjects().add(subject);
            ensureStarterTopicsForSubject(subject.getName());
            selectedSubjectId = subject.getId();
        } else {
            String previousName = existing.getName();
            existing.setName(normalizedName);
            existing.setAttendedClasses(attendedClasses);
            existing.setTotalClasses(totalClasses);
            existing.setPriority(priority);
            if (!previousName.equalsIgnoreCase(normalizedName)) {
                renameSubjectReferences(previousName, normalizedName);
            }
            attendanceService.touchHistory(existing);
            ensureStarterTopicsForSubject(existing.getName());
            selectedSubjectId = existing.getId();
        }

        persistChanges();
    }

    public void onDeleteSelectedSubject() {
        if (selectedSubjectId == null) {
            DialogUtils.showError(mainFrame, "Select a subject before deleting it.");
            return;
        }

        String removedSubjectName = removeSubject(selectedSubjectId);
        if (removedSubjectName == null) {
            return;
        }

        removeSyllabusEntriesForSubject(removedSubjectName);
        removeDependenciesForSubject(removedSubjectName);

        selectedSubjectId = null;
        persistChanges();
    }

    public void onPredictionChanged(int futureAttendedClasses, int futureTotalClasses) {
        if (mainFrame == null) {
            return;
        }
        SubjectRecord selectedSubject = getSelectedSubject();
        if (selectedSubject == null) {
            mainFrame.getAttendancePanel().showPrediction(0.0, BunkStatus.DANGER);
            return;
        }
        if (futureAttendedClasses < 0 || futureTotalClasses < 0 || futureAttendedClasses > futureTotalClasses) {
            mainFrame.getAttendancePanel().showPrediction(0.0, BunkStatus.DANGER);
            return;
        }
        double prediction = attendanceService.predictAttendance(selectedSubject, futureAttendedClasses, futureTotalClasses);
        mainFrame.getAttendancePanel().showPrediction(prediction, attendanceService.determineStatus(prediction));
    }

    public void onAddTask(String title, String dueDateText, PriorityLevel priority) {
        if (title == null || title.trim().isEmpty()) {
            DialogUtils.showError(mainFrame, "Task title is required.");
            return;
        }
        try {
            LocalDate dueDate = LocalDate.parse(dueDateText.trim());
            data.getTasks().add(new PlannerTask(title.trim(), dueDate, priority));
            persistChanges();
        } catch (DateTimeParseException ex) {
            DialogUtils.showError(mainFrame, "Use yyyy-MM-dd for task due dates.");
        }
    }

    public void onMarkSelectedTaskComplete(String taskId) {
        PlannerTask task = findTaskById(taskId);
        if (task == null) {
            DialogUtils.showError(mainFrame, "Select a task before marking it complete.");
            return;
        }
        task.setCompleted(true);
        persistChanges();
    }

    public void onDeleteSelectedTask(String taskId) {
        if (taskId == null) {
            DialogUtils.showError(mainFrame, "Select a task before deleting it.");
            return;
        }
        Iterator<PlannerTask> iterator = data.getTasks().iterator();
        while (iterator.hasNext()) {
            if (taskId.equals(iterator.next().getId())) {
                iterator.remove();
                persistChanges();
                return;
            }
        }
    }

    public void onSyllabusSearchChanged(String query) {
        this.syllabusQuery = query == null ? "" : query.trim();
        refreshViews();
    }

    public void onAddTopic(String subjectName, String unitName, String topicName) {
        if (subjectName == null || subjectName.trim().isEmpty()
                || unitName == null || unitName.trim().isEmpty()
                || topicName == null || topicName.trim().isEmpty()) {
            DialogUtils.showError(mainFrame, "Subject, unit, and topic are all required.");
            return;
        }
        data.getSyllabusTopics().add(new SyllabusTopic(subjectName.trim(), unitName.trim(), topicName.trim()));
        persistChanges();
    }

    public void onAddDependency(String fromSubject, String toSubject) {
        if (fromSubject == null || toSubject == null || fromSubject.trim().isEmpty() || toSubject.trim().isEmpty()) {
            DialogUtils.showError(mainFrame, "Select both subjects before creating a dependency.");
            return;
        }
        if (fromSubject.equalsIgnoreCase(toSubject)) {
            DialogUtils.showError(mainFrame, "A subject cannot depend on itself.");
            return;
        }

        for (SubjectDependency dependency : data.getDependencies()) {
            if (dependency.getFromSubject().equalsIgnoreCase(fromSubject)
                    && dependency.getToSubject().equalsIgnoreCase(toSubject)) {
                DialogUtils.showError(mainFrame, "That dependency already exists.");
                return;
            }
        }

        data.getDependencies().add(new SubjectDependency(fromSubject, toSubject));
        persistChanges();
    }

    private void openMainFrame() {
        if (welcomeFrame != null) {
            welcomeFrame.dispose();
            welcomeFrame = null;
        }

        if (mainFrame == null) {
            mainFrame = new MainFrame();
            mainFrame.bindController(this);
        }
        mainFrame.setVisible(true);
        mainFrame.showSection(MainFrame.SECTION_DASHBOARD);
        refreshViews();
    }

    private AppData loadOrCreateEmpty() {
        try {
            return storageService.load();
        } catch (IOException ex) {
            return new AppData();
        }
    }

    private void refreshViews() {
        if (mainFrame == null) {
            return;
        }

        SubjectRecord selectedSubject = ensureSelectedSubject();
        List<SubjectRecord> visibleSubjects = getVisibleSubjects();

        refreshDashboard();
        refreshAttendance(selectedSubject, visibleSubjects);
        refreshPlanner();
        refreshSyllabus();
    }

    private void saveData(boolean showMessage) {
        try {
            storageService.save(data);
            if (showMessage && mainFrame != null) {
                DialogUtils.showInfo(mainFrame, "Project data saved successfully.");
            }
        } catch (IOException ex) {
            if (mainFrame != null) {
                DialogUtils.showError(mainFrame, "Unable to save data: " + ex.getMessage());
            }
        }
    }

    private SubjectRecord getSelectedSubject() {
        return findSubjectById(selectedSubjectId);
    }

    private SubjectRecord ensureSelectedSubject() {
        SubjectRecord selectedSubject = getSelectedSubject();
        if (selectedSubject == null && !data.getSubjects().isEmpty()) {
            selectedSubjectId = data.getSubjects().get(0).getId();
            selectedSubject = getSelectedSubject();
        }
        return selectedSubject;
    }

    private SubjectRecord findSubjectById(String subjectId) {
        if (subjectId == null) {
            return null;
        }
        for (SubjectRecord subject : data.getSubjects()) {
            if (subjectId.equals(subject.getId())) {
                return subject;
            }
        }
        return null;
    }

    private PlannerTask findTaskById(String taskId) {
        if (taskId == null) {
            return null;
        }
        for (PlannerTask task : data.getTasks()) {
            if (taskId.equals(task.getId())) {
                return task;
            }
        }
        return null;
    }

    private SubjectRecord findSubjectByName(String name) {
        if (name == null) {
            return null;
        }
        for (SubjectRecord subject : data.getSubjects()) {
            if (subject.getName().equalsIgnoreCase(name.trim())) {
                return subject;
            }
        }
        return null;
    }

    private void renameSubjectReferences(String previousName, String updatedName) {
        for (SyllabusTopic topic : data.getSyllabusTopics()) {
            if (previousName.equalsIgnoreCase(topic.getSubjectName())) {
                topic.setSubjectName(updatedName);
            }
        }
        for (SubjectDependency dependency : data.getDependencies()) {
            if (previousName.equalsIgnoreCase(dependency.getFromSubject())) {
                dependency.setFromSubject(updatedName);
            }
            if (previousName.equalsIgnoreCase(dependency.getToSubject())) {
                dependency.setToSubject(updatedName);
            }
        }
    }

    private void ensureStarterTopicsForSubject(String subjectName) {
        boolean exists = false;
        for (SyllabusTopic topic : data.getSyllabusTopics()) {
            if (subjectName.equalsIgnoreCase(topic.getSubjectName())) {
                exists = true;
                break;
            }
        }
        if (exists) {
            return;
        }

        SubjectRecord subject = findSubjectByName(subjectName);
        if (subject == null) {
            return;
        }
        List<SubjectRecord> singleSubject = new ArrayList<SubjectRecord>();
        singleSubject.add(subject.copy());
        data.getSyllabusTopics().addAll(DemoDataFactory.createStarterTopics(singleSubject));
    }

    private void showSection(String section) {
        if (mainFrame != null) {
            mainFrame.showSection(section);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean hasInvalidAttendanceValues(int attendedClasses, int totalClasses) {
        return attendedClasses < 0 || totalClasses <= 0 || attendedClasses > totalClasses;
    }

    private void persistChanges() {
        saveData(false);
        refreshViews();
    }

    private String removeSubject(String subjectId) {
        Iterator<SubjectRecord> subjectIterator = data.getSubjects().iterator();
        while (subjectIterator.hasNext()) {
            SubjectRecord subject = subjectIterator.next();
            if (subject.getId().equals(subjectId)) {
                subjectIterator.remove();
                return subject.getName();
            }
        }
        return null;
    }

    private void removeSyllabusEntriesForSubject(String subjectName) {
        Iterator<SyllabusTopic> topicIterator = data.getSyllabusTopics().iterator();
        while (topicIterator.hasNext()) {
            if (subjectName.equalsIgnoreCase(topicIterator.next().getSubjectName())) {
                topicIterator.remove();
            }
        }
    }

    private void removeDependenciesForSubject(String subjectName) {
        Iterator<SubjectDependency> dependencyIterator = data.getDependencies().iterator();
        while (dependencyIterator.hasNext()) {
            SubjectDependency dependency = dependencyIterator.next();
            if (subjectName.equalsIgnoreCase(dependency.getFromSubject())
                    || subjectName.equalsIgnoreCase(dependency.getToSubject())) {
                dependencyIterator.remove();
            }
        }
    }

    private List<SubjectRecord> getVisibleSubjects() {
        List<SubjectRecord> visibleSubjects = attendanceService.searchSubjects(data.getSubjects(), subjectQuery);
        if (subjectSortMode == SubjectSortMode.LOWEST_ATTENDANCE) {
            return attendanceService.sortByLowestAttendance(visibleSubjects);
        }
        if (subjectSortMode == SubjectSortMode.PRIORITY) {
            return attendanceService.sortByPriority(visibleSubjects);
        }
        return visibleSubjects;
    }

    private void refreshDashboard() {
        double overallAttendance = attendanceService.calculateOverallAttendance(data.getSubjects());
        BunkStatus overallStatus = attendanceService.determineStatus(overallAttendance);
        int overallSafeBuffer = attendanceService.calculateOverallSafeBuffer(data.getSubjects());
        List<PlannerTask> upcomingTasks = plannerService.getUpcomingTasks(data.getTasks(), 5);

        DashboardPanel dashboardPanel = mainFrame.getDashboardPanel();
        dashboardPanel.refresh(
                overallAttendance,
                overallStatus,
                overallSafeBuffer,
                plannerService.countOpenTasks(data.getTasks()),
                upcomingTasks,
                chartService.createAttendanceBarChart(data.getSubjects(), attendanceService),
                chartService.createTrendChart(data.getSubjects()));
    }

    private void refreshAttendance(SubjectRecord selectedSubject, List<SubjectRecord> visibleSubjects) {
        AttendancePanel attendancePanel = mainFrame.getAttendancePanel();
        attendancePanel.refresh(
                visibleSubjects,
                selectedSubject,
                attendanceService,
                chartService.createAttendanceBarChart(visibleSubjects, attendanceService),
                chartService.createTrendChart(data.getSubjects()));
    }

    private void refreshPlanner() {
        PlannerPanel plannerPanel = mainFrame.getPlannerPanel();
        plannerPanel.refresh(
                plannerService.sortTasks(data.getTasks()),
                attendanceService.sortByPriority(data.getSubjects()),
                plannerService.countOpenTasks(data.getTasks()));
    }

    private void refreshSyllabus() {
        List<SyllabusTopic> searchResults = syllabusService.searchTopics(data.getSyllabusTopics(), syllabusQuery);
        Map<String, List<String>> graph = syllabusService.buildDependencyGraph(data.getDependencies(), data.getSubjects());
        SyllabusPanel syllabusPanel = mainFrame.getSyllabusPanel();
        syllabusPanel.refresh(
                syllabusService.buildTreeModel(data.getSyllabusTopics()),
                graph,
                searchResults,
                new ArrayList<String>(syllabusService.collectSubjectNames(data)));
    }
}
