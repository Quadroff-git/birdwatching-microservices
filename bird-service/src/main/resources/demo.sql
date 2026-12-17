INSERT INTO birds (scientific_name, family, conservation_status, average_wingspan, average_weight, created_at, updated_at)
VALUES ('Alcedo atthis', 'Alcedinidae', 'LEAST_CONCERN', 26, 40, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('Erithacus rubecula', 'Muscicapidae', 'LEAST_CONCERN', 21, 17, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('Parus major', 'Paridae', 'LEAST_CONCERN', 24, 18, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('Pyrrhula pyrrhula', 'Fringillidae', 'LEAST_CONCERN', 26, 25, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('Ciconia ciconia', 'Ciconiidae', 'LEAST_CONCERN', 190, 3400, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('Anas platyrhynchos', 'Anatidae', 'LEAST_CONCERN', 90, 1100, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (scientific_name) DO NOTHING;

INSERT INTO bird_translations (bird_id, language_code, common_name, typical_habitat, diet, description)
SELECT b.id, t.lang, t.common_name, t.habitat, t.diet, t.description
FROM birds b JOIN (VALUES
 ('Alcedo atthis','ru','Обыкновенный зимородок','Реки и ручьи','Мелкая рыба','Поджидает добычу на ветке над водой. В полёте хорошо видна ярко-голубая спина.'),
 ('Alcedo atthis','en','Common kingfisher','Rivers and streams','Small fish','Often perches on a branch just above the water.'),
 ('Erithacus rubecula','ru','Зарянка','Сады и лесные опушки','Насекомые и ягоды','Узнаваема по оранжевой грудке. Часто ищет корм на земле под кустами.'),
 ('Erithacus rubecula','en','European robin','Gardens and woodland edges','Insects and berries','Look for an orange breast and a habit of foraging on the ground.'),
 ('Parus major','ru','Большая синица','Парки и смешанные леса','Насекомые и семена','Чёрная полоска делит жёлтую грудку пополам. На голове заметны белые щёки.'),
 ('Parus major','en','Great tit','Parks and mixed woodland','Insects and seeds','Has white cheeks and a black stripe down the yellow breast.'),
 ('Pyrrhula pyrrhula','ru','Обыкновенный снегирь','Хвойные леса и сады','Семена и почки','У самца розово-красная грудка. Чёрная шапочка и короткий толстый клюв есть у обоих полов.'),
 ('Pyrrhula pyrrhula','en','Eurasian bullfinch','Conifer forests and gardens','Seeds and buds','A stocky finch with a black cap and a short bill.'),
 ('Ciconia ciconia','ru','Белый аист','Луга и поймы рек','Земноводные и насекомые','В полёте вытягивает шею и длинные красные ноги. Часто гнездится рядом с человеком.'),
 ('Ciconia ciconia','en','White stork','Meadows and floodplains','Amphibians and insects','Flies with neck and legs stretched out.'),
 ('Anas platyrhynchos','ru','Кряква','Пруды и озёра','Растения и беспозвоночные','У селезня в брачном наряде зелёная голова с белым кольцом на шее.'),
 ('Anas platyrhynchos','en','Mallard','Ponds and lakes','Plants and invertebrates','Breeding males have a green head with a white neck ring.')
) AS t(scientific_name, lang, common_name, habitat, diet, description)
ON b.scientific_name = t.scientific_name
ON CONFLICT DO NOTHING;
