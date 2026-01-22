package com.graduation.service;

import com.graduation.dao.*;
import com.graduation.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

/**
 * 统计服务
 */
public class StatsService {

    private UserDAO userDAO;
    private ProjectDAO projectDAO;
    private SelectionDAO selectionDAO;
    private ProgressDAO progressDAO;
    private DefenseDAO defenseDAO;

    public StatsService() {
        this.userDAO = new UserDAO();
        this.projectDAO = new ProjectDAO();
        this.selectionDAO = new SelectionDAO();
        this.progressDAO = new ProgressDAO();
        this.defenseDAO = new DefenseDAO();
    }

    /**
     * 获取总览统计数据
     * @return Map包含: totalStudents, totalProjects, totalSelections, selectionRate
     */
    public Map<String, Object> getOverviewStats() throws SQLException {
        Map<String, Object> stats = new HashMap<>();

        // 总学生数
        int totalStudents = userDAO.countByRole("student");
        stats.put("totalStudents", totalStudents);

        // 总课题数
        int totalProjects = projectDAO.count();
        stats.put("totalProjects", totalProjects);

        // 总选题数
        int totalSelections = selectionDAO.count();
        stats.put("totalSelections", totalSelections);

        // 选题率
        double selectionRate = totalStudents > 0 ?
            (double) totalSelections / totalStudents * 100 : 0.0;
        stats.put("selectionRate", new BigDecimal(selectionRate).setScale(2, BigDecimal.ROUND_HALF_UP));

        // 已发布课题数
        int publishedProjects = projectDAO.findByStatus("published").size();
        stats.put("publishedProjects", publishedProjects);

        // 进行中选题数
        int activeSelections = selectionDAO.findByStatus("approved").size();
        stats.put("activeSelections", activeSelections);

        return stats;
    }

    /**
     * 获取选题统计数据
     * @return Map包含: pendingCount, approvedCount, rejectedCount, categoryDistribution
     */
    public Map<String, Object> getSelectionStats() throws SQLException {
        Map<String, Object> stats = new HashMap<>();

        // 各状态选题数
        int pendingCount = selectionDAO.findByStatus("pending").size();
        int approvedCount = selectionDAO.findByStatus("approved").size();
        int rejectedCount = selectionDAO.findByStatus("rejected").size();

        stats.put("pendingCount", pendingCount);
        stats.put("approvedCount", approvedCount);
        stats.put("rejectedCount", rejectedCount);

        // 按类别统计课题数
        List<Project> allProjects = projectDAO.findAll();
        Map<String, Integer> categoryDistribution = new HashMap<>();
        for (Project project : allProjects) {
            String category = project.getCategory();
            if (category == null || category.isEmpty()) {
                category = "未分类";
            }
            categoryDistribution.put(category, categoryDistribution.getOrDefault(category, 0) + 1);
        }
        stats.put("categoryDistribution", categoryDistribution);

        // 按难度统计课题数
        Map<String, Integer> difficultyDistribution = new HashMap<>();
        difficultyDistribution.put("easy", 0);
        difficultyDistribution.put("medium", 0);
        difficultyDistribution.put("hard", 0);

        for (Project project : allProjects) {
            String difficulty = project.getDifficulty();
            if (difficulty != null && difficultyDistribution.containsKey(difficulty)) {
                difficultyDistribution.put(difficulty, difficultyDistribution.get(difficulty) + 1);
            }
        }
        stats.put("difficultyDistribution", difficultyDistribution);

        return stats;
    }

    /**
     * 获取完成率统计数据
     * @return Map包含: completionRate, avgProgressWeeks, defendedCount, gradeDistribution
     */
    public Map<String, Object> getCompletionStats() throws SQLException {
        Map<String, Object> stats = new HashMap<>();

        // 已批准的选题数
        List<Selection> approvedSelections = selectionDAO.findByStatus("approved");
        int totalApproved = approvedSelections.size();

        // 已答辩数
        int defendedCount = defenseDAO.countByStatus("completed");
        stats.put("defendedCount", defendedCount);

        // 完成率（基于答辩）
        double completionRate = totalApproved > 0 ?
            (double) defendedCount / totalApproved * 100 : 0.0;
        stats.put("completionRate", new BigDecimal(completionRate).setScale(2, BigDecimal.ROUND_HALF_UP));

        // 平均进度周数
        int totalProgressRecords = progressDAO.count();
        double avgProgressWeeks = totalApproved > 0 ?
            (double) totalProgressRecords / totalApproved : 0.0;
        stats.put("avgProgressWeeks", new BigDecimal(avgProgressWeeks).setScale(2, BigDecimal.ROUND_HALF_UP));

        // 成绩分布（从答辩记录统计）
        List<Defense> completedDefenses = defenseDAO.findByStatus("completed");
        Map<String, Integer> gradeDistribution = new HashMap<>();
        gradeDistribution.put("优秀(90-100)", 0);
        gradeDistribution.put("良好(80-89)", 0);
        gradeDistribution.put("中等(70-79)", 0);
        gradeDistribution.put("及格(60-69)", 0);
        gradeDistribution.put("不及格(<60)", 0);

        for (Defense defense : completedDefenses) {
            BigDecimal score = defense.getScore();
            if (score != null) {
                int scoreValue = score.intValue();
                if (scoreValue >= 90) {
                    gradeDistribution.put("优秀(90-100)", gradeDistribution.get("优秀(90-100)") + 1);
                } else if (scoreValue >= 80) {
                    gradeDistribution.put("良好(80-89)", gradeDistribution.get("良好(80-89)") + 1);
                } else if (scoreValue >= 70) {
                    gradeDistribution.put("中等(70-79)", gradeDistribution.get("中等(70-79)") + 1);
                } else if (scoreValue >= 60) {
                    gradeDistribution.put("及格(60-69)", gradeDistribution.get("及格(60-69)") + 1);
                } else {
                    gradeDistribution.put("不及格(<60)", gradeDistribution.get("不及格(<60)") + 1);
                }
            }
        }
        stats.put("gradeDistribution", gradeDistribution);

        // 计算平均分
        if (!completedDefenses.isEmpty()) {
            BigDecimal totalScore = BigDecimal.ZERO;
            int scoreCount = 0;
            for (Defense defense : completedDefenses) {
                if (defense.getScore() != null) {
                    totalScore = totalScore.add(defense.getScore());
                    scoreCount++;
                }
            }
            if (scoreCount > 0) {
                BigDecimal avgScore = totalScore.divide(new BigDecimal(scoreCount), 2, BigDecimal.ROUND_HALF_UP);
                stats.put("avgScore", avgScore);
            }
        }

        return stats;
    }

    /**
     * 获取教师统计数据
     * @param teacherId 教师ID
     * @return Map包含该教师的课题数、指导学生数、已完成答辩数等
     */
    public Map<String, Object> getTeacherStats(Integer teacherId) throws SQLException {
        Map<String, Object> stats = new HashMap<>();

        // 教师课题数
        int projectCount = projectDAO.countByTeacherId(teacherId);
        stats.put("projectCount", projectCount);

        // 指导学生数（通过选题）
        List<Selection> selections = selectionDAO.findByTeacherId(teacherId);
        int studentCount = 0;
        int completedCount = 0;
        for (Selection sel : selections) {
            if ("approved".equals(sel.getStatus())) {
                studentCount++;
            }
        }
        stats.put("studentCount", studentCount);

        // 已完成答辩数
        List<Defense> defenses = new ArrayList<>();
        for (Selection sel : selections) {
            Defense defense = defenseDAO.findByStudentId(sel.getStudentId());
            if (defense != null && "completed".equals(defense.getStatus())) {
                defenses.add(defense);
                completedCount++;
            }
        }
        stats.put("completedCount", completedCount);

        // 计算该教师指导学生的平均分
        if (!defenses.isEmpty()) {
            BigDecimal totalScore = BigDecimal.ZERO;
            int scoreCount = 0;
            for (Defense defense : defenses) {
                if (defense.getScore() != null) {
                    totalScore = totalScore.add(defense.getScore());
                    scoreCount++;
                }
            }
            if (scoreCount > 0) {
                BigDecimal avgScore = totalScore.divide(new BigDecimal(scoreCount), 2, BigDecimal.ROUND_HALF_UP);
                stats.put("avgScore", avgScore);
            }
        }

        return stats;
    }
}
