INSERT INTO activities
    (id, category_id, generation_id, title, description, activity_date, display_month, display_order)
SELECT fixture.id, c.id, g.id, fixture.title, '테스트 활동 설명', fixture.activity_date,
       fixture.display_month, fixture.display_order
FROM (VALUES
    (202, 'OT', 14, '두 번째 OT', NULL, 3, 2),
    (201, 'OT', 14, '첫 번째 OT', DATE '2026-03-10', 3, 1),
    (203, 'IDEATHON', 14, '아이디어톤', NULL, 5, 1),
    (204, 'OT', 13, '13기 OT', NULL, 3, 1),
    (205, 'REGULAR_SESSION', NULL, '공동 정기 세션', NULL, NULL, 1)
) AS fixture(id, category_code, generation_number, title, activity_date, display_month, display_order)
JOIN activity_categories c ON c.code = fixture.category_code
LEFT JOIN generations g ON g.number = fixture.generation_number;

INSERT INTO activity_images (activity_id, image_url, alt_text, display_order) VALUES
    (201, 'https://example.com/ot-2.webp', NULL, 2),
    (201, 'https://example.com/ot-1.webp', 'OT 단체 사진', 1);
