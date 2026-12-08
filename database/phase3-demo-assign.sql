USE bankresolve_db;
-- Temporary helper until the admin assignment screen exists (Phase 4): assigns every OPEN complaint to the demo officer.
INSERT INTO assignments(complaint_id,officer_id,assigned_by) SELECT c.complaint_id,(SELECT user_id FROM users WHERE email='officer@bankresolve.demo'),(SELECT user_id FROM users WHERE email='admin@bankresolve.demo') FROM complaints c WHERE c.status='OPEN';
INSERT INTO complaint_history(complaint_id,old_status,new_status,changed_by,remarks) SELECT c.complaint_id,'OPEN','ASSIGNED',(SELECT user_id FROM users WHERE email='admin@bankresolve.demo'),'Assigned to officer' FROM complaints c WHERE c.status='OPEN';
UPDATE complaints SET status='ASSIGNED' WHERE status='OPEN';
