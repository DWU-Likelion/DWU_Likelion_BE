INSERT INTO events (id, name, event_type, held_at) VALUES
    (101, '테스트 중앙 해커톤', 'CENTRAL_HACKATHON', DATE '2026-08-01'),
    (102, '테스트 아이디어톤', 'IDEATHON', NULL);

INSERT INTO projects
    (id, generation_id, event_id, team_name, service_name, summary, description,
     presentation_file_url, presentation_file_type)
SELECT fixture.id, g.id, fixture.event_id, fixture.team_name, fixture.service_name, '테스트 요약',
       fixture.description, fixture.file_url, fixture.file_type
FROM (VALUES
    (101, 14, 101, '수상 팀', '수상 서비스', '상세 소개', 'https://example.com/test.pdf', 'PDF'),
    (103, 14, 102, '진출 팀', '진출 서비스', NULL, NULL, NULL),
    (104, 13, 101, '참가 팀', '참가 서비스', NULL, NULL, NULL)
) AS fixture(id, generation_number, event_id, team_name, service_name, description, file_url, file_type)
JOIN generations g ON g.number = fixture.generation_number;

INSERT INTO project_members (project_id, name, display_order) VALUES
    (101, '둘째 팀원', 2),
    (101, '첫째 팀원', 1);

INSERT INTO project_images (project_id, image_url, image_type, display_order) VALUES
    (101, 'https://example.com/slide-2.webp', 'PPT', 2),
    (101, 'https://example.com/photo-2.jpg', 'PROJECT_PHOTO', 2),
    (101, 'https://example.com/slide-1.webp', 'PPT', 1),
    (101, 'https://example.com/photo-1.jpg', 'PROJECT_PHOTO', 1);

INSERT INTO project_awards (project_id, award_type, award_name) VALUES
    (101, 'FINALIST', '본선 진출'),
    (101, 'EXCELLENCE', '우수상'),
    (103, 'FINALIST', '본선 진출');
