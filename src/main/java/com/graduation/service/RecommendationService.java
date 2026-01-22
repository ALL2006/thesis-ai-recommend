package com.graduation.service;

import com.graduation.dao.*;
import com.graduation.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

/**
 * 智能推荐服务
 */
public class RecommendationService {

    private StudentProfileDAO studentProfileDAO;
    private ProjectDAO projectDAO;
    private RecommendationDAO recommendationDAO;
    private UserDAO userDAO;

    public RecommendationService() {
        this.studentProfileDAO = new StudentProfileDAO();
        this.projectDAO = new ProjectDAO();
        this.recommendationDAO = new RecommendationDAO();
        this.userDAO = new UserDAO();
    }

    /**
     * 生成学生智能推荐
     * @param studentId 学生ID
     * @return 推荐列表（按分数降序）
     */
    public List<Recommendation> generateRecommendations(Integer studentId) throws SQLException {
        // 1. 获取学生画像
        StudentProfile profile = studentProfileDAO.findByStudentId(studentId);
        if (profile == null) {
            return new ArrayList<>();
        }

        // 2. 获取用户信息（专业）
        User user = userDAO.findById(studentId);
        if (user == null) {
            return new ArrayList<>();
        }

        // 3. 获取所有可选题
        List<Project> availableProjects = projectDAO.findAvailable();
        if (availableProjects == null || availableProjects.isEmpty()) {
            return new ArrayList<>();
        }

        // 4. 计算每个课题的匹配分数
        List<Recommendation> recommendations = new ArrayList<>();
        String studentMajor = user.getMajor() != null ? user.getMajor() : "";

        for (Project project : availableProjects) {
            BigDecimal score = calculateScore(profile, project, studentMajor);
            if (score.compareTo(BigDecimal.ZERO) > 0) {
                Recommendation rec = new Recommendation();
                rec.setStudentId(studentId);
                rec.setProjectId(project.getProjectId());
                rec.setScore(score);
                rec.setReason(generateReason(profile, project, studentMajor, score));
                recommendations.add(rec);
            }
        }

        // 5. 按分数降序排序
        Collections.sort(recommendations, new Comparator<Recommendation>() {
            @Override
            public int compare(Recommendation r1, Recommendation r2) {
                return r2.getScore().compareTo(r1.getScore());
            }
        });

        // 6. 保存前10个推荐
        List<Recommendation> topRecommendations = new ArrayList<>();
        int limit = Math.min(10, recommendations.size());
        for (int i = 0; i < limit; i++) {
            topRecommendations.add(recommendations.get(i));
        }

        if (!topRecommendations.isEmpty()) {
            // 先删除旧推荐
            recommendationDAO.deleteByStudentId(studentId);
            // 批量插入新推荐
            recommendationDAO.batchInsert(topRecommendations);
        }

        return topRecommendations;
    }

    /**
     * 计算课题匹配分数（0-100）
     * 权重：专业30% + 技能40% + GPA难度匹配20% + 类别兴趣10%
     */
    private BigDecimal calculateScore(StudentProfile profile, Project project, String studentMajor) {
        double totalScore = 0.0;

        // 1. 专业匹配 (30分) - 通过项目类别匹配
        double majorScore = calculateMajorMatch(studentMajor, project.getCategory());
        totalScore += majorScore * 0.3;

        // 2. 技能匹配 (40分) - 项目描述包含学生技能
        double skillScore = calculateSkillMatch(profile.getSkills(), project.getDescription());
        totalScore += skillScore * 0.4;

        // 3. GPA难度匹配 (20分) - GPA越高推荐难度越高的课题
        double difficultyScore = calculateDifficultyMatch(profile.getGpa(), project.getDifficulty());
        totalScore += difficultyScore * 0.2;

        // 4. 兴趣类别匹配 (10分)
        double interestScore = calculateInterestMatch(profile.getInterests(), project.getCategory());
        totalScore += interestScore * 0.1;

        return new BigDecimal(totalScore).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 计算专业匹配分数 (0-100)
     * 基于项目类别与学生专业的相关性
     */
    private double calculateMajorMatch(String major, String category) {
        if (major == null || category == null) {
            return 50.0; // 默认中等分数
        }

        String majorLower = major.toLowerCase();
        String categoryLower = category.toLowerCase();

        // 完全匹配
        if (majorLower.contains(categoryLower) || categoryLower.contains(majorLower)) {
            return 100.0;
        }

        // IT相关匹配
        if ((majorLower.contains("计算机") || majorLower.contains("软件") || majorLower.contains("计科")) &&
            (categoryLower.contains("软件") || categoryLower.contains("系统") || categoryLower.contains("算法"))) {
            return 90.0;
        }

        // 数据相关匹配
        if ((majorLower.contains("数据") || majorLower.contains("统计")) &&
            categoryLower.contains("数据")) {
            return 90.0;
        }

        // 默认分数
        return 60.0;
    }

    /**
     * 计算技能匹配分数 (0-100)
     * 基于项目描述是否包含学生技能关键词
     */
    private double calculateSkillMatch(String skills, String description) {
        if (skills == null || skills.trim().isEmpty()) {
            return 50.0;
        }

        if (description == null) {
            return 30.0;
        }

        String[] skillArray = skills.split("[,，]");
        String descLower = description.toLowerCase();
        int matchCount = 0;

        for (String skill : skillArray) {
            String skillTrimmed = skill.trim().toLowerCase();
            if (!skillTrimmed.isEmpty() && descLower.contains(skillTrimmed)) {
                matchCount++;
            }
        }

        if (skillArray.length == 0) {
            return 50.0;
        }

        double matchRatio = (double) matchCount / skillArray.length;
        return Math.min(100.0, matchRatio * 100 + 30); // 基础30分 + 匹配分数
    }

    /**
     * 计算难度匹配分数 (0-100)
     * GPA越高，难度越高的课题匹配度越高
     */
    private double calculateDifficultyMatch(Double gpa, String difficulty) {
        if (gpa == null) {
            gpa = 3.0; // 默认GPA
        }

        if (difficulty == null) {
            difficulty = "medium";
        }

        double gpaNormalized = (gpa - 2.0) / 2.0; // 归一化到 0-1
        gpaNormalized = Math.max(0.0, Math.min(1.0, gpaNormalized));

        double difficultyValue;
        switch (difficulty.toLowerCase()) {
            case "easy":
                difficultyValue = 0.3;
                break;
            case "medium":
                difficultyValue = 0.6;
                break;
            case "hard":
                difficultyValue = 1.0;
                break;
            default:
                difficultyValue = 0.6;
        }

        // 计算匹配度：GPA与难度接近时分数高
        double diff = Math.abs(gpaNormalized - difficultyValue);
        return Math.max(0.0, 100.0 - diff * 100);
    }

    /**
     * 计算兴趣匹配分数 (0-100)
     */
    private double calculateInterestMatch(String interests, String category) {
        if (interests == null || interests.trim().isEmpty()) {
            return 50.0;
        }

        if (category == null) {
            return 30.0;
        }

        String[] interestArray = interests.split("[,，]");
        String categoryLower = category.toLowerCase();

        for (String interest : interestArray) {
            String interestTrimmed = interest.trim().toLowerCase();
            if (!interestTrimmed.isEmpty() &&
                (categoryLower.contains(interestTrimmed) || interestTrimmed.contains(categoryLower))) {
                return 100.0;
            }
        }

        return 50.0;
    }

    /**
     * 生成推荐理由
     */
    private String generateReason(StudentProfile profile, Project project, String major, BigDecimal score) {
        List<String> reasons = new ArrayList<>();

        // 技能匹配
        if (profile.getSkills() != null && !profile.getSkills().isEmpty()) {
            String[] skills = profile.getSkills().split("[,，]");
            for (String skill : skills) {
                if (project.getDescription() != null &&
                    project.getDescription().toLowerCase().contains(skill.trim().toLowerCase())) {
                    reasons.add("该项目需要[" + skill.trim() + "]技能，与您的技能匹配");
                    break;
                }
            }
        }

        // 兴趣匹配
        if (profile.getInterests() != null && !profile.getInterests().isEmpty()) {
            String[] interests = profile.getInterests().split("[,，]");
            for (String interest : interests) {
                if (project.getCategory() != null &&
                    project.getCategory().toLowerCase().contains(interest.trim().toLowerCase())) {
                    reasons.add("项目类别[" + project.getCategory() + "]符合您的兴趣方向");
                    break;
                }
            }
        }

        // 难度匹配
        if (profile.getGpa() != null) {
            String difficultyText = "";
            if ("easy".equals(project.getDifficulty()) && profile.getGpa() < 3.0) {
                difficultyText = "项目难度适合您当前水平";
            } else if ("hard".equals(project.getDifficulty()) && profile.getGpa() >= 3.5) {
                difficultyText = "您的GPA足以应对项目挑战";
            } else if ("medium".equals(project.getDifficulty())) {
                difficultyText = "项目难度适中";
            }
            if (!difficultyText.isEmpty()) {
                reasons.add(difficultyText);
            }
        }

        if (reasons.isEmpty()) {
            reasons.add("综合匹配度较高，推荐选择");
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < reasons.size(); i++) {
            if (i > 0) {
                result.append("；");
            }
            result.append(reasons.get(i));
        }
        return result.toString();
    }
}
