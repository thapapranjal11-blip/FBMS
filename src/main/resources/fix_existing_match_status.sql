USE football_management;

UPDATE matches m
JOIN match_results r ON r.match_id = m.match_id
SET m.status = 'FINISHED'
WHERE m.status = 'SCHEDULED';
