package com.bankresolve.dao;
import java.sql.SQLException;
import java.util.*;
public class ReportDAO {
    public List<Map<String, Object>> byPriority() throws SQLException { return AdminDAO.query("SELECT priority label,COUNT(*) value FROM complaints GROUP BY priority ORDER BY FIELD(priority,'CRITICAL','HIGH','MEDIUM','LOW')"); }
    public List<Map<String, Object>> avgResolutionByCategory() throws SQLException { return AdminDAO.query("SELECT k.name label,ROUND(AVG(TIMESTAMPDIFF(MINUTE,c.created_at,h.changed_at))/60,1) value FROM complaint_history h JOIN complaints c ON c.complaint_id=h.complaint_id JOIN complaint_categories k ON k.category_id=c.category_id WHERE h.new_status='RESOLVED' GROUP BY k.name"); }
    public Map<String, Object> sla() throws SQLException { return AdminDAO.query("SELECT COALESCE(SUM(h.changed_at<=s.deadline),0) on_time,COALESCE(SUM(h.changed_at>s.deadline),0) late FROM complaint_history h JOIN sla_records s ON s.complaint_id=h.complaint_id WHERE h.new_status='RESOLVED'").get(0); }
    public List<Map<String, Object>> officerPerformance() throws SQLException { return AdminDAO.query("SELECT u.full_name officer,COUNT(DISTINCT h.complaint_id) resolved,ROUND(AVG(TIMESTAMPDIFF(MINUTE,c.created_at,h.changed_at))/60,1) avg_hours FROM complaint_history h JOIN users u ON u.user_id=h.changed_by JOIN complaints c ON c.complaint_id=h.complaint_id WHERE h.new_status='RESOLVED' AND u.role='OFFICER' GROUP BY u.full_name ORDER BY resolved DESC"); }
    public Map<String, Object> feedbackStats() throws SQLException { return AdminDAO.query("SELECT COUNT(*) total,ROUND(AVG(rating),2) avg_rating,COALESCE(SUM(satisfied),0) satisfied FROM feedback").get(0); }
    public List<Map<String, Object>> ratings() throws SQLException { return AdminDAO.query("SELECT rating label,COUNT(*) value FROM feedback GROUP BY rating ORDER BY rating"); }
}
