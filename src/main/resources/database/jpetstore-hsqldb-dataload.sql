--
--    Copyright 2010-2026 the original author or authors.
--
--    Licensed under the Apache License, Version 2.0 (the "License");
--    you may not use this file except in compliance with the License.
--    You may obtain a copy of the License at
--
--       https://www.apache.org/licenses/LICENSE-2.0
--
--    Unless required by applicable law or agreed to in writing, software
--    distributed under the License is distributed on an "AS IS" BASIS,
--    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
--    See the License for the specific language governing permissions and
--    limitations under the License.
--

INSERT INTO sequence VALUES('ordernum', 1000);

INSERT INTO signon VALUES('j2ee','j2ee');
INSERT INTO signon VALUES('ACID','ACID');

INSERT INTO account VALUES('j2ee','yourname@yourdomain.com','ABC', 'XYX', 'OK', '901 San Antonio Road', 'MS UCUP02-206', 'Palo Alto', 'CA', '94303', 'USA',  '555-555-5555');
INSERT INTO account VALUES('ACID','acid@yourdomain.com','ABC', 'XYX', 'OK', '901 San Antonio Road', 'MS UCUP02-206', 'Palo Alto', 'CA', '94303', 'USA',  '555-555-5555');

INSERT INTO profile VALUES('j2ee','english','DOGS',1,1);
INSERT INTO profile VALUES('ACID','english','CATS',1,1);

INSERT INTO bannerdata VALUES ('FISH','<image src="/jpetstore/images/banner_fish.gif">');
INSERT INTO bannerdata VALUES ('CATS','<image src="/jpetstore/images/banner_cats.gif">');
INSERT INTO bannerdata VALUES ('DOGS','<image src="/jpetstore/images/banner_dogs.gif">');
INSERT INTO bannerdata VALUES ('REPTILES','<image src="/jpetstore/images/banner_reptiles.gif">');
INSERT INTO bannerdata VALUES ('BIRDS','<image src="/jpetstore/images/banner_birds.gif">');



INSERT INTO supplier VALUES (1,'XYZ Pets','AC','600 Avon Way','','Los Angeles','CA','94024','212-947-0797');
INSERT INTO supplier VALUES (2,'ABC Pets','AC','700 Abalone Way','','San Francisco ','CA','94024','415-947-0797');



INSERT INTO bannerdata VALUES ('SMALLPETS','Small Pets');
INSERT INTO CATEGORY (CATID,NAME,DESCN) VALUES ('DOGS','Dogs','Dogs catalog.');
INSERT INTO CATEGORY (CATID,NAME,DESCN) VALUES ('CATS','Cats','Cats catalog.');
INSERT INTO CATEGORY (CATID,NAME,DESCN) VALUES ('SMALLPETS','Small Pets','Small Pets catalog.');
INSERT INTO CATEGORY (CATID,NAME,DESCN) VALUES ('FISH','Fish','Fish catalog.');
INSERT INTO CATEGORY (CATID,NAME,DESCN) VALUES ('BIRDS','Birds','Birds catalog.');
INSERT INTO CATEGORY (CATID,NAME,DESCN) VALUES ('REPTILES','Reptiles','Reptiles catalog.');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-01','DOGS','Golden Retriever','<img src="/jpetstore/images/products/DOG-01.jpg" alt="Golden Retriever" width="160"> Golden Retriever','LARGE','HIGH','MODERATE','General characteristics: Golden coat and floppy ears. Requires regular exercise and brushing.
Behavior and activity: Often sociable and responsive to reward-based training. Enjoys retrieving games and regular walks.
Care and environment: Needs daily exercise, companionship and brushing of its dense double coat; suits households able to provide time for both.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-02','DOGS','Labrador Retriever','<img src="/jpetstore/images/products/DOG-02.jpg" alt="Labrador Retriever" width="160"> Labrador Retriever','LARGE','HIGH','MODERATE','General characteristics: Short dense coat and athletic build. Needs exercise and weight management.
Behavior and activity: Often outgoing and food-motivated, with an athletic retrieving background. Enjoys swimming where safe, games and walks.
Care and environment: Needs regular exercise, portion control and coat maintenance; benefits from structured training and family interaction.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-02.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-03','DOGS','Poodle','<img src="/jpetstore/images/products/DOG-03.jpg" alt="Poodle" width="160"> Poodle','VARIABLE','HIGH','MODERATE','General characteristics: Curly coat and intelligent, active temperament. Requires frequent grooming.
Behavior and activity: Typically alert, trainable and playful. Toy, miniature and standard varieties differ substantially in size.
Care and environment: Needs mental challenges, exercise appropriate to size, and regular clipping and brushing of the curly coat.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-03.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-04','DOGS','Maltese','<img src="/jpetstore/images/products/DOG-04.jpg" alt="Maltese" width="160"> Maltese','SMALL','MEDIUM','MODERATE','General characteristics: Long white coat. Requires brushing and gentle handling.
Behavior and activity: Often affectionate and attentive to companions. Its small frame suits indoor living with regular play and short walks.
Care and environment: Long coats require frequent brushing or trimming; gentle handling and dental care are important.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-04.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-05','DOGS','Pomeranian','<img src="/jpetstore/images/products/DOG-05.jpg" alt="Pomeranian" width="160"> Pomeranian','SMALL','MEDIUM','MODERATE','General characteristics: Fluffy double coat and compact build. Regular brushing is important.
Behavior and activity: Often lively, alert and vocal despite its small size. Enjoys short walks and interactive play.
Care and environment: Needs double-coat brushing, consistent training and protection from rough handling; compact housing can work with adequate activity.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-05.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-06','DOGS','Chihuahua','<img src="/jpetstore/images/products/DOG-06.jpg" alt="Chihuahua" width="160"> Chihuahua','SMALL','MEDIUM','MODERATE','General characteristics: Very small dog with prominent ears. Needs gentle handling and warmth.
Behavior and activity: Often alert and closely attached to familiar people; confidence and sociability vary.
Care and environment: Needs gentle handling, dental care, protection from cold and regular short exercise; avoid assuming small size means no training is needed.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-06.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-07','DOGS','Shiba Inu','<img src="/jpetstore/images/products/DOG-07.jpg" alt="Shiba Inu" width="160"> Shiba Inu','MEDIUM','HIGH','MODERATE','General characteristics: Spitz-type dog with upright ears and curled tail. Needs consistent training.
Behavior and activity: Often independent, alert and curious. A secure lead and enclosure are useful because pursuit behavior can be strong.
Care and environment: Needs daily exercise, early socialization, patient training and seasonal coat brushing.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-07.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-08','DOGS','Pembroke Welsh Corgi','<img src="/jpetstore/images/products/DOG-08.jpg" alt="Pembroke Welsh Corgi" width="160"> Pembroke Welsh Corgi','MEDIUM','HIGH','MODERATE','General characteristics: Short legs and long body. Requires exercise and weight management.
Behavior and activity: Often attentive and energetic, reflecting its herding background. Enjoys training and interactive games.
Care and environment: Needs regular exercise and weight control; avoid excessive impact on its long, low-set body.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-08.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-09','DOGS','Beagle','<img src="/jpetstore/images/products/DOG-09.jpg" alt="Beagle" width="160"> Beagle','MEDIUM','HIGH','MODERATE','General characteristics: Scent hound with floppy ears. Needs enrichment and secure outdoor space.
Behavior and activity: Often sociable and curious, with a strong interest in scents. May be vocal and follow scent trails.
Care and environment: Needs walks, scent-based enrichment, secure containment and portion control.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-09.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-10','DOGS','Siberian Husky','<img src="/jpetstore/images/products/DOG-10.jpg" alt="Siberian Husky" width="160"> Siberian Husky','LARGE','HIGH','HARD','General characteristics: Thick double coat and athletic build. Needs substantial exercise and secure containment.
Behavior and activity: Often energetic and social, with an endurance-oriented working background. May roam if containment is inadequate.
Care and environment: Needs substantial daily activity, secure outdoor access, coat care and precautions against overheating.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-10.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-11','DOGS','Border Collie','<img src="/jpetstore/images/products/DOG-11.jpg" alt="Border Collie" width="160"> Border Collie','MEDIUM','HIGH','HARD','General characteristics: Athletic herding dog. Requires extensive mental and physical stimulation.
Behavior and activity: Often highly responsive to training and movement, with strong herding tendencies.
Care and environment: Needs sustained mental and physical enrichment, structured activities and an owner able to meet demanding exercise needs.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-11.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-12','DOGS','French Bulldog','<img src="/jpetstore/images/products/DOG-12.jpg" alt="French Bulldog" width="160"> French Bulldog','SMALL','LOW','HARD','General characteristics: Compact flat-faced dog. Requires heat and breathing precautions.
Behavior and activity: Often companion-oriented and playful, but exercise tolerance varies. Short-muzzled anatomy can restrict breathing and heat tolerance.
Care and environment: Needs gentle activity, cool conditions and veterinary attention to breathing concerns; compact living does not eliminate these needs.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-12.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-13','DOGS','Dachshund','<img src="/jpetstore/images/products/DOG-13.jpg" alt="Dachshund" width="160"> Dachshund','SMALL','MEDIUM','MODERATE','General characteristics: Long body and short legs. Requires precautions against spinal strain.
Behavior and activity: Often curious and bold, with a scent-hunting background. Enjoys exploration and moderate exercise.
Care and environment: Needs weight control and precautions against repeated high-impact jumping; coat maintenance varies by coat type.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-13.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-14','DOGS','Shih Tzu','<img src="/jpetstore/images/products/DOG-14.jpg" alt="Shih Tzu" width="160"> Shih Tzu','SMALL','MEDIUM','MODERATE','General characteristics: Long coat and short muzzle. Requires grooming and heat precautions.
Behavior and activity: Often companion-oriented and comfortable with indoor routines and gentle play.
Care and environment: Needs regular coat and facial care, moderate exercise and protection from overheating associated with a short muzzle.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/DOG-14.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-15','DOGS','Jindo','<img src="/jpetstore/images/items/DOG-15-01.jpg" alt="Jindo" width="160"> Jindo','MEDIUM','HIGH','MODERATE','General characteristics: Korean spitz-type dog with upright ears. Needs socialization and exercise.
Behavior and activity: Often alert and independent, with a strong attachment to familiar handlers. Social behavior varies.
Care and environment: Needs consistent socialization, reward-based training, secure exercise and coat maintenance.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/items/DOG-15-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-01','CATS','Korean Domestic Shorthair','<img src="/jpetstore/images/items/CAT-01-01.jpg" alt="Korean Domestic Shorthair" width="160"> Korean Domestic Shorthair','MEDIUM','MEDIUM','MODERATE','General characteristics: Domestic shorthaired cat with variable coat colors and patterns. Individual temperament varies.
Behavior and activity: A broad domestic shorthair population rather than a uniform pedigree breed. Body size, coat pattern and social behavior vary widely.
Care and environment: Needs balanced nutrition, scratching surfaces, hiding places, daily play and routine veterinary care; no fixed temperament should be assumed.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/items/CAT-01-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-02','CATS','British Shorthair','<img src="/jpetstore/images/products/CAT-02.jpg" alt="British Shorthair" width="160"> British Shorthair','MEDIUM','LOW','MODERATE','General characteristics: Dense coat and rounded face. Needs play and weight management.
Behavior and activity: Often relatively calm and independent, with a sturdy build and dense short coat.
Care and environment: Needs interactive play, portion control, scratching areas and regular brushing; may suit quieter indoor households.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/CAT-02.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-03','CATS','Russian Blue','<img src="/jpetstore/images/products/CAT-03.jpg" alt="Russian Blue" width="160"> Russian Blue','MEDIUM','MEDIUM','MODERATE','General characteristics: Blue-gray short coat and slender build. Benefits from quiet spaces and enrichment.
Behavior and activity: Often described as observant and reserved with unfamiliar people, while engaging with familiar companions.
Care and environment: Benefits from predictable routines, quiet retreats, daily play and occasional coat brushing.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/CAT-03.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-04','CATS','Persian','<img src="/jpetstore/images/products/CAT-04.jpg" alt="Persian" width="160"> Persian','MEDIUM','LOW','HARD','General characteristics: Long coat and often shortened face. Requires frequent grooming and health monitoring.
Behavior and activity: Often described as calm and less inclined to vigorous climbing than some breeds.
Care and environment: Long coats require frequent grooming; shortened facial anatomy in some lines warrants eye and breathing care. Needs indoor enrichment.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/CAT-04.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-05','CATS','Siamese','<img src="/jpetstore/images/products/CAT-05.jpg" alt="Siamese" width="160"> Siamese','MEDIUM','HIGH','MODERATE','General characteristics: Color-point coat and slender body. Often vocal and socially interactive.
Behavior and activity: Often vocal, curious and socially interactive. Enjoys climbing, puzzle toys and attention.
Care and environment: Needs daily play, companionship and opportunities to explore; may not suit households seeking a consistently quiet cat.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/CAT-05.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-06','CATS','Ragdoll','<img src="/jpetstore/images/products/CAT-06.jpg" alt="Ragdoll" width="160"> Ragdoll','LARGE','MEDIUM','MODERATE','General characteristics: Semi-long color-point coat. Needs brushing and indoor enrichment.
Behavior and activity: Often described as gentle and people-oriented, though tolerance of handling is individual.
Care and environment: Needs coat brushing, scratching and climbing opportunities, play and appropriate nutrition for its large frame.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/CAT-06.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-07','CATS','Maine Coon','<img src="/jpetstore/images/products/CAT-07.jpg" alt="Maine Coon" width="160"> Maine Coon','LARGE','MEDIUM','MODERATE','General characteristics: Large cat with long coat and tufted ears. Requires regular grooming.
Behavior and activity: Often sociable and playful, with a substantial frame and semi-long coat.
Care and environment: Needs sturdy climbing surfaces, spacious resting areas, regular grooming and portion control.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/CAT-07.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-08','CATS','Bengal','<img src="/jpetstore/images/items/CAT-08-01.jpg" alt="Bengal" width="160"> Bengal','MEDIUM','HIGH','HARD','General characteristics: Spotted or marbled coat. Needs substantial play and enrichment.
Behavior and activity: Often active, inquisitive and interested in climbing and interactive tasks.
Care and environment: Needs substantial play, vertical space, puzzle enrichment and secure housing; may be demanding for owners seeking a low-activity companion.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/items/CAT-08-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-01','SMALLPETS','Syrian Hamster','<img src="/jpetstore/images/products/SMP-01.jpg" alt="Syrian Hamster" width="160"> Syrian Hamster','SMALL','MEDIUM','MODERATE','General characteristics: Typically solitary hamster. Needs deep bedding and suitable exercise wheel.
Behavior and activity: Generally solitary and most active around dusk or at night. Enjoys burrowing, foraging and running.
Care and environment: Needs a secure enclosure with deep bedding, hides and a suitably sized solid running wheel; housing adults together risks conflict.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/SMP-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-04','SMALLPETS','Guinea Pig','<img src="/jpetstore/images/products/SMP-04.jpg" alt="Guinea Pig" width="160"> Guinea Pig','SMALL','MEDIUM','MODERATE','General characteristics: Social herbivore requiring hay, vitamin C and compatible companionship.
Behavior and activity: Social grazing mammal that communicates through sounds and benefits from compatible companionship.
Care and environment: Needs abundant grass hay, dietary vitamin C, a spacious floor area, hiding places and gentle handling.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/SMP-04.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-06','SMALLPETS','Netherland Dwarf Rabbit','<img src="/jpetstore/images/products/SMP-06.jpg" alt="Netherland Dwarf Rabbit" width="160"> Netherland Dwarf Rabbit','SMALL','MEDIUM','MODERATE','General characteristics: Compact rabbit with short ears. Requires hay and space to exercise.
Behavior and activity: Small rabbit variety that enjoys exploration, chewing and resting in sheltered areas. Handling tolerance varies.
Care and environment: Needs hay-based nutrition, safe exercise space, enrichment, compatible companionship and rabbit-experienced veterinary care.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/SMP-06.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-08','SMALLPETS','African Pygmy Hedgehog','<img src="/jpetstore/images/products/SMP-08.jpg" alt="African Pygmy Hedgehog" width="160"> African Pygmy Hedgehog','SMALL','MEDIUM','HARD','General characteristics: Nocturnal spiny mammal. Needs appropriate warmth and specialized care.
Behavior and activity: Generally nocturnal and solitary; may curl into a ball when disturbed.
Care and environment: Needs stable suitable warmth, hiding places, a safe running wheel and a species-appropriate diet; requires access to exotic-animal veterinary care.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/SMP-08.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-01','FISH','Goldfish','<img src="/jpetstore/images/products/FSH-01.jpg" alt="Goldfish" width="160"> Goldfish','VARIABLE','MEDIUM','MODERATE','General characteristics: Freshwater fish with varied body and fin shapes. Requires adequate filtration and space.
Behavior and activity: Active freshwater fish with considerable variation between common and fancy forms. Often searches the substrate for food.
Care and environment: Needs a spacious aquarium, effective biological filtration and regular water testing; a small unfiltered bowl is unsuitable.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/FSH-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-02','FISH','Guppy','<img src="/jpetstore/images/products/FSH-02.jpg" alt="Guppy" width="160"> Guppy','SMALL','MEDIUM','MODERATE','General characteristics: Small livebearing fish with colorful tails. Requires stable water conditions.
Behavior and activity: Small active livebearer, often kept in compatible groups. Males and females may reproduce readily.
Care and environment: Needs a cycled aquarium with stable water chemistry, suitable temperature and cover; plan for offspring and avoid fin-nipping tankmates.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/FSH-02.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-03','FISH','Betta','<img src="/jpetstore/images/products/FSH-03.jpg" alt="Betta" width="160"> Betta','SMALL','MEDIUM','MODERATE','General characteristics: Colorful fish with variable fin shapes. Needs heated filtered water and careful tankmate selection.
Behavior and activity: Surface-oriented tropical fish; males commonly show territorial behavior toward other males.
Care and environment: Needs a heated, filtered aquarium with gentle flow, surface access and hiding places; select tankmates carefully.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/FSH-03.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-04','FISH','Neon Tetra','<img src="/jpetstore/images/products/FSH-04.jpg" alt="Neon Tetra" width="160"> Neon Tetra','SMALL','MEDIUM','MODERATE','General characteristics: Small schooling fish with blue and red stripes. Needs a suitable group and stable water.
Behavior and activity: Small shoaling fish that generally feels more secure in a compatible group.
Care and environment: Needs stable tropical freshwater conditions, planted cover and peaceful tankmates; avoid abrupt changes in water chemistry.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/FSH-04.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-05','FISH','Freshwater Angelfish','<img src="/jpetstore/images/products/FSH-05.jpg" alt="Freshwater Angelfish" width="160"> Freshwater Angelfish','MEDIUM','MEDIUM','MODERATE','General characteristics: Tall laterally compressed fish with elongated fins. Needs a suitable tall aquarium.
Behavior and activity: Tall-bodied tropical cichlid that may become territorial during breeding and may prey on very small fish.
Care and environment: Needs a mature aquarium with sufficient vertical space, stable warm water and carefully selected tankmates.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/FSH-05.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-06','FISH','Discus','<img src="/jpetstore/images/products/FSH-06.jpg" alt="Discus" width="160"> Discus','MEDIUM','MEDIUM','HARD','General characteristics: Round-bodied tropical fish. Requires carefully controlled warm water.
Behavior and activity: Social tropical cichlid with a laterally compressed, rounded body. Sensitive to unsuitable water conditions.
Care and environment: Needs a mature aquarium, consistently warm clean water, appropriate food and diligent water-quality monitoring.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/FSH-06.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-07','FISH','Platy','<img src="/jpetstore/images/products/FSH-07.jpg" alt="Platy" width="160"> Platy','SMALL','MEDIUM','MODERATE','General characteristics: Colorful livebearing freshwater fish. Needs stable water and suitable tankmates.
Behavior and activity: Generally active livebearing fish that can coexist with compatible peaceful species. Reproduces readily.
Care and environment: Needs a cycled aquarium, stable water conditions, swimming space and cover; plan for population growth.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/FSH-07.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-08','FISH','Corydoras','<img src="/jpetstore/images/products/FSH-08.jpg" alt="Corydoras" width="160"> Corydoras','SMALL','MEDIUM','MODERATE','General characteristics: Bottom-dwelling catfish with barbels. Needs suitable substrate and compatible groups.
Behavior and activity: A group of bottom-oriented catfish species that forage using sensitive barbels. Adult size and needs vary by species.
Care and environment: Needs compatible conspecifics, smooth substrate, suitable sinking food and clean, oxygenated water; not merely an aquarium cleaner.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/FSH-08.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-01','BIRDS','Budgerigar','<img src="/jpetstore/images/products/BRD-01.jpg" alt="Budgerigar" width="160"> Budgerigar','SMALL','HIGH','MODERATE','General characteristics: Small parrot with varied plumage colors. Needs social interaction and flight opportunities.
Behavior and activity: Often social, inquisitive and vocal; enjoys flight, foraging and interaction.
Care and environment: Needs a spacious safe enclosure, daily opportunities for movement, varied enrichment, appropriate diet and social contact.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/BRD-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-02','BIRDS','Cockatiel','<img src="/jpetstore/images/products/BRD-02.jpg" alt="Cockatiel" width="160"> Cockatiel','SMALL','HIGH','MODERATE','General characteristics: Crested parrot with long tail. Needs enrichment and social contact.
Behavior and activity: Often social and expressive, with calls and whistles; behavior varies with socialization.
Care and environment: Needs flight and exercise opportunities, safe perches, foraging enrichment and a balanced diet; protect from household airborne hazards.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/BRD-02.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-03','BIRDS','Lovebird','<img src="/jpetstore/images/items/BRD-03-01.jpg" alt="Lovebird" width="160"> Lovebird','SMALL','HIGH','MODERATE','General characteristics: Compact colorful parrot. Needs social enrichment and suitable housing.
Behavior and activity: Small active parrots that may form strong social bonds and defend space. Species and individual behavior vary.
Care and environment: Needs secure flight space, chewable enrichment, appropriate nutrition and compatible social arrangements.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/items/BRD-03-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-04','BIRDS','Canary','<img src="/jpetstore/images/products/BRD-04.jpg" alt="Canary" width="160"> Canary','SMALL','MEDIUM','MODERATE','General characteristics: Small songbird with variable plumage. Needs room to fly and balanced nutrition.
Behavior and activity: Often active and valued for song, though singing varies by sex and individual. Usually less suited to frequent handling than companion parrots.
Care and environment: Needs horizontal flight space, safe perches, bathing opportunities and balanced nutrition.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/BRD-04.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-05','BIRDS','Java Sparrow','<img src="/jpetstore/images/products/BRD-05.jpg" alt="Java Sparrow" width="160"> Java Sparrow','SMALL','MEDIUM','MODERATE','General characteristics: Finch with stout beak. Needs suitable social housing and flight space.
Behavior and activity: Social finch with a sturdy bill; enjoys flying and foraging with compatible companions.
Care and environment: Needs spacious flight housing, suitable social grouping, varied perches and species-appropriate food.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/BRD-05.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-06','BIRDS','Zebra Finch','<img src="/jpetstore/images/products/BRD-06.jpg" alt="Zebra Finch" width="160"> Zebra Finch','SMALL','HIGH','MODERATE','General characteristics: Small active finch with distinctive markings. Needs compatible companionship.
Behavior and activity: Active social finch that communicates with frequent calls and spends time flying and foraging.
Care and environment: Needs compatible companionship, horizontal flight space, appropriate diet and opportunities for natural activity.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/BRD-06.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-01','REPTILES','Leopard Gecko','<img src="/jpetstore/images/products/RPT-01.jpg" alt="Leopard Gecko" width="160"> Leopard Gecko','SMALL','LOW','MODERATE','General characteristics: Spotted terrestrial gecko. Requires a temperature gradient and appropriate diet.
Behavior and activity: Terrestrial gecko often active at dusk or night. Uses sheltered spaces and may shed its tail when stressed.
Care and environment: Needs a thermal gradient, secure hides including a humid hide, appropriate insect prey and suitable calcium provision.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/RPT-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-02','REPTILES','Crested Gecko','<img src="/jpetstore/images/items/RPT-02-01.jpg" alt="Crested Gecko" width="160"> Crested Gecko','SMALL','MEDIUM','MODERATE','General characteristics: Arboreal gecko with prominent crests. Requires climbing space and suitable humidity.
Behavior and activity: Arboreal gecko generally active at dusk or night, using branches and elevated cover.
Care and environment: Needs vertical climbing space, appropriate humidity with ventilation, safe temperatures and a nutritionally complete species-appropriate diet.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/items/RPT-02-01.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-03','REPTILES','Bearded Dragon','<img src="/jpetstore/images/products/RPT-03.jpg" alt="Bearded Dragon" width="160"> Bearded Dragon','MEDIUM','MEDIUM','HARD','General characteristics: Spiny-bodied lizard. Requires UVB lighting, basking heat and suitable nutrition.
Behavior and activity: Diurnal lizard that basks and explores terrestrial environments. Diet changes with growth stage.
Care and environment: Needs adequate enclosure space, UVB exposure, basking heat, a thermal gradient and balanced age-appropriate nutrition.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/RPT-03.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-04','REPTILES','Corn Snake','<img src="/jpetstore/images/products/RPT-04.jpg" alt="Corn Snake" width="160"> Corn Snake','MEDIUM','LOW','MODERATE','General characteristics: Slender snake with varied color morphs. Requires secure housing and thermal gradient.
Behavior and activity: Generally secretive but exploratory snake with varied color morphs. Activity often increases around dusk.
Care and environment: Needs escape-resistant housing, a thermal gradient, secure hides and appropriate whole-prey feeding.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/RPT-04.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-05','REPTILES','Ball Python','<img src="/jpetstore/images/products/RPT-05.jpg" alt="Ball Python" width="160"> Ball Python','MEDIUM','LOW','HARD','General characteristics: Stocky snake with varied patterns. Needs appropriate humidity and secure hides.
Behavior and activity: Often secretive and may curl tightly when threatened. Typically spends substantial time under cover.
Care and environment: Needs secure hides, stable humidity, a thermal gradient and appropriate whole-prey feeding; feeding and shedding should be monitored.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/RPT-05.jpg');
INSERT INTO PRODUCT (PRODUCTID,CATEGORY,NAME,DESCN,SIZE_TYPE,ACTIVITY_LEVEL,CARE_LEVEL,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-06','REPTILES','Russian Tortoise','<img src="/jpetstore/images/products/RPT-06.jpg" alt="Russian Tortoise" width="160"> Russian Tortoise','MEDIUM','LOW','HARD','General characteristics: Terrestrial tortoise with rounded shell. Requires UVB, appropriate diet and space.
Behavior and activity: Terrestrial herbivorous tortoise that explores and digs. Long-term housing commitment is important.
Care and environment: Needs substantial floor space, appropriate UVB and basking conditions, a suitable high-fiber plant diet and secure shelter.
Note: These are general breed or species tendencies; individual appearance, behavior and needs may vary.','images/products/RPT-06.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-01-01','DOG-01','100.00','60.00','1','P','Gold / Cream; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a predominantly golden coat, with lighter cream fur around the muzzle, neck and chest. The face has short, smooth fur, while the neck and chest have longer, slightly wavy feathering. Its ears hang beside the face. It has a broad muzzle and a black nose.','images/items/DOG-01-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-01-02','DOG-01','100.00','60.00','1','P','Gold; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a rich golden coat with short fur across the face and longer, wavy feathering around the neck and chest. Its ears are broad and hang beside the head. The muzzle is wide, with a large black nose and dark eyes.','images/items/DOG-01-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-01-03','DOG-01','100.00','60.00','1','P','Cream; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a pale cream coat with a slightly warmer shade on the ears. The face and front legs have relatively short fur, while the chest has soft, longer fur. It has hanging ears, dark eyes and a broad black nose.','images/items/DOG-01-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-01-04','DOG-01','100.00','60.00','1','P','Gold / Cream; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has golden fur, with lighter cream areas on the muzzle and neck. Longer, gently wavy fur covers the hanging ears and lower neck. The muzzle is broad and straight, ending in a dark nose.','images/items/DOG-01-04.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-02-01','DOG-02','100.00','60.00','1','P','Brown; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a dark chocolate-brown coat with short, close-lying fur. Its ears are broad and hang downward. The head has a long, broad muzzle and a brown nose, with no distinct patches visible on the coat.','images/items/DOG-02-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-02-02','DOG-02','100.00','60.00','1','P','Gold / Cream; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a short golden coat with paler cream fur on the lower muzzle and chest. Its ears hang close to the sides of the head. It has a broad muzzle, dark eyes and a pinkish-brown nose.','images/items/DOG-02-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-02-03','DOG-02','100.00','60.00','1','P','Cream / Gold; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a pale golden and cream coat with short, smooth fur. The muzzle and lower legs are lighter than the back and ears. It has a broad head, hanging ears and a thick tail that narrows toward the tip.','images/items/DOG-02-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-02-04','DOG-02','100.00','60.00','1','P','Brown; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has an even chocolate-brown coat with short, smooth fur. Its ear is broad and hangs beside the cheek. The side profile shows a broad, elongated muzzle, a brown nose and an amber-brown eye.','images/items/DOG-02-04.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-03-01','DOG-03','100.00','60.00','1','P','Cream / White; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has pale cream and white fur with loose curls across the head and longer, wavy hair around the ears. Its ears hang beside the face rather than standing upright. The muzzle is relatively narrow, with a dark nose.','images/items/DOG-03-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-03-02','DOG-03','100.00','60.00','1','P','Gray / Black; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a charcoal-gray coat with dense, tight curls and darker areas around the face. Rounded masses of curly fur cover the ears and head. The legs and tail also carry thick curls, and the nose is dark.','images/items/DOG-03-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-03-03','DOG-03','100.00','60.00','1','P','White / Cream; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has fluffy white fur with light cream shading around the ears and muzzle. Loose curls cover the body and legs. The face is rounded by its coat, with dark eyes and a pinkish-brown nose.','images/items/DOG-03-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-03-04','DOG-03','100.00','60.00','1','P','Black / Gray; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has dense black and charcoal-gray curls over its body and legs. Lighter gray hair is visible around the muzzle. Its ears hang beside the head, and the tail has a rounded tuft of curled fur.','images/items/DOG-03-04.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-03-05','DOG-03','100.00','60.00','1','P','Orange; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has an apricot-orange coat with dense curls. Rounded, voluminous fur covers the top of the head, while longer curls frame the hanging ears. The muzzle has much shorter hair, and the tail carries longer fur.','images/items/DOG-03-05.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-04-01','DOG-04','100.00','60.00','1','P','White; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a white coat with soft, slightly wavy hair. Longer strands frame the face and chest, and the ears hang beneath the surrounding fur. Dark eyes and a small black nose contrast with the pale coat.','images/items/DOG-04-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-04-02','DOG-04','100.00','60.00','1','P','White; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a white coat with very long, straight, silky-looking hair along the sides and chest. Long facial hair forms a central part and surrounds a short muzzle. Its eyes and nose are dark, and the ears are mostly covered by hair.','images/items/DOG-04-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-05-01','DOG-05','100.00','60.00','1','P','Orange / Cream; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has orange fur on the upper head and cream fur on the cheeks and lower muzzle. Its ears are upright and triangular, with long hair around their edges. A thick ruff surrounds the neck, and the muzzle is pointed with a black nose.','images/items/DOG-05-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-05-02','DOG-05','100.00','60.00','1','P','Black / Tan / Cream; tricolor',NULL,NULL,NULL,NULL,'TRICOLOR','UNKNOWN','The dog has a dense black coat with tan markings above the eyes, on the muzzle and on the legs. A lighter cream patch crosses the chest. It has small upright ears, a thick neck ruff and a heavily furred tail curled over the back.','images/items/DOG-05-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-05-03','DOG-05','100.00','60.00','1','P','Orange / Cream; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has orange fur across the forehead and cream fur around the cheeks, muzzle and chest. The coat is dense and fluffy, especially around the neck. It has upright triangular ears, dark rounded eyes and a small black nose.','images/items/DOG-05-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-05-04','DOG-05','100.00','60.00','1','P','Orange / Cream; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a fluffy orange coat with a broad cream area across the chest and lighter fur on the paws. A full ruff surrounds the compact face. It has small ears partly hidden by fur, dark eyes and a short dark muzzle.','images/items/DOG-05-04.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-06-01','DOG-06','100.00','60.00','1','P','Tan / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a short tan coat with white fur on the muzzle, chest and lower legs. A white blaze runs between the eyes. Its ears are large and upright, the eyes are rounded, and the tail is slender and curved.','images/items/DOG-06-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-06-02','DOG-06','100.00','60.00','1','P','Black / White / Gray; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a short black coat with a white chest patch and small white areas on the toes. Gray-white hair is visible around the muzzle and eyes. It has very large upright ears, a narrow muzzle and slender legs.','images/items/DOG-06-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-06-03','DOG-06','100.00','60.00','1','P','Tan / Cream; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a pale tan coat with softer cream shading on the body and legs. Its fur is short and fine. The visible ear is large and triangular, and the muzzle is small with a dark nose.','images/items/DOG-06-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-07-01','DOG-07','100.00','60.00','1','P','Red / Cream; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has reddish-brown fur across the head and back, with cream fur on the cheeks, muzzle and lower body. Its coat is dense and relatively short. It has upright triangular ears, dark eyes and a tapered muzzle.','images/items/DOG-07-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-07-02','DOG-07','100.00','60.00','1','P','Red / Cream; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has red-gold fur on the forehead, ears and neck, with cream cheeks and a pale lower muzzle. Its ears are upright and triangular. The coat is short and dense, and the muzzle ends in a black nose.','images/items/DOG-07-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-07-03','DOG-07','100.00','60.00','1','P','Red / Cream; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a dense reddish-brown coat with cream markings on the cheeks and legs. Its ears are small and triangular. The muzzle is tapered, and the thickly furred tail forms a tight curl.','images/items/DOG-07-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-08-01','DOG-08','100.00','60.00','1','P','Tan / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has tan fur with a broad white chest, white paws and a white blaze down the face. Its ears are large and upright. It has a dense medium-length coat, a long body and short legs.','images/items/DOG-08-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-08-02','DOG-08','100.00','60.00','1','P','Tan / White / Black; tricolor',NULL,NULL,NULL,NULL,'TRICOLOR','UNKNOWN','The dog has a tan coat with white fur on the muzzle, chest and paws. Dark shading covers parts of the forehead, ears and back. It has large upright ears, a long body and short, sturdy legs.','images/items/DOG-08-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-08-03','DOG-08','100.00','60.00','1','P','Tan / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has tan fur across the back and upper sides, with white fur on the chest, belly and lower legs. Its ears are upright and pointed. The body is long and low, with short legs and a dense coat.','images/items/DOG-08-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-08-04','DOG-08','100.00','60.00','1','P','Tan / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has tan fur on the head and upper body, with a white muzzle, chest and visible paws. A narrow pale stripe runs up the face. It has large upright ears, dark eyes and thick fur around the neck.','images/items/DOG-08-04.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-09-01','DOG-09','100.00','60.00','1','P','Tan / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a short tan coat on the head and ears, with a broad white facial blaze and white lower muzzle and chest. Its ears are long, rounded and hang beside the cheeks. The muzzle is broad, with a black nose and dark eyes.','images/items/DOG-09-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-09-02','DOG-09','100.00','60.00','1','P','Brown / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has reddish-brown fur over the head and hanging ears, with a narrow white forehead blaze that widens over the muzzle. White fur is also visible on the chest. Its coat is short, and the eyes are dark and rounded.','images/items/DOG-09-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-10-01','DOG-10','100.00','60.00','1','P','Black / Gray / White; tricolor',NULL,NULL,NULL,NULL,'TRICOLOR','UNKNOWN','The dog has a dense dark gray and black coat with a white chest, white legs and a sharply contrasting white facial mask. Its ears are upright and triangular. The muzzle is long, with a pinkish-brown nose.','images/items/DOG-10-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-10-02','DOG-10','100.00','60.00','1','P','Brown / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a thick reddish-brown coat with a white facial mask, cheeks and chest. Its upright ears have pale inner fur. The face has a long, straight muzzle and a pinkish-brown nose.','images/items/DOG-10-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-11-01','DOG-11','100.00','60.00','1','P','Black / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a predominantly black coat with white fur on the muzzle, chest and legs. A white stripe runs up the center of the face. Its ears are pointed and upright, and the body has a relatively lean outline.','images/items/DOG-11-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-11-02','DOG-11','100.00','60.00','1','P','Black / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has long black fur across the back and sides, with a broad white neck ruff, chest and lower legs. The muzzle is mostly white with small dark markings. Its ears fold at the tips, and the tail is long and heavily furred.','images/items/DOG-11-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-11-03','DOG-11','100.00','60.00','1','P','Black / White / Tan; tricolor',NULL,NULL,NULL,NULL,'TRICOLOR','UNKNOWN','The dog has a long black coat with a white facial blaze, muzzle, chest and front legs. Tan markings appear on the cheeks and above the eyes. Its ears fold outward, and long feathered fur covers the chest and legs.','images/items/DOG-11-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-12-01','DOG-12','100.00','60.00','1','P','Cream; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a short cream coat with darker shading around the muzzle. Its ears are large, upright and rounded at the tips. It has a broad head, a very short muzzle, facial folds and a compact body with short legs.','images/items/DOG-12-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-12-02','DOG-12','100.00','60.00','1','P','Cream; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has a pale cream coat with short, smooth fur and a dark muzzle. Its ears are broad and upright. The head is square, with facial folds and a short nose, while the chest and forelegs are thick and compact.','images/items/DOG-12-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-12-03','DOG-12','100.00','60.00','1','P','Black / White; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The dog has a short white coat with large black patches on the head and body. A broad white stripe divides the dark areas of the face. It has large upright ears, a short broad muzzle and a compact body.','images/items/DOG-12-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-13-01','DOG-13','100.00','60.00','1','P','Black / Tan; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a smooth black coat with tan markings above the eyes and along the muzzle and cheeks. Its muzzle is long and narrow, ending in a black nose. The ear hangs beside the head, and the visible fur lies close to the skin.','images/items/DOG-13-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-13-02','DOG-13','100.00','60.00','1','P','Black / Tan; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has short black fur with distinct tan spots above the eyes and tan areas on the cheeks and lower muzzle. Its ears are long, rounded and hang down. The head has an elongated muzzle and a dark nose.','images/items/DOG-13-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-13-03','DOG-13','100.00','60.00','1','P','Brown / Tan; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The dog has a smooth chocolate-brown coat with lighter tan markings on the muzzle and lower legs. Its ears are long and hanging. The body is elongated with short legs, and the tail is slender and tapering.','images/items/DOG-13-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-14-01','DOG-14','100.00','60.00','1','P','Tan / White / Brown; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The dog has long tan and white fur with darker brown hair around the ears and face. A pale central area surrounds the short muzzle. The ears are hidden under long hanging hair, and the face has a thick beard-like fringe.','images/items/DOG-14-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-14-02','DOG-14','100.00','60.00','1','P','White / Tan / Gray; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The dog has a white coat with tan patches on the body and gray-brown hair around the face and ears. The body fur is shorter than the long facial and tail hair. Its muzzle is short, and its feathered tail curves over the back.','images/items/DOG-14-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('DOG-15-01','DOG-15','100.00','60.00','1','P','Cream / White; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The dog has pale cream-white fur with a soft, dense texture. Its ears are small and fold downward. It has a short tapered muzzle, dark eyes, a black nose and relatively broad paws.','images/items/DOG-15-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-01-01','CAT-01','80.00','48.00','1','P','Black / White; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The cat has short white fur with large black patches over the ears, upper face, back and tail. A white stripe separates the dark facial patches, and the muzzle, chest and legs are white. It has upright triangular ears and a pink nose.','images/items/CAT-01-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-02-01','CAT-02','80.00','48.00','1','P','Gray; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The cat has an even gray coat with short, dense, plush-looking fur. Its face is rounded, with full cheeks and a short broad muzzle. The ears are small and rounded at the tips, and the tail is thick.','images/items/CAT-02-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-02-02','CAT-02','80.00','48.00','1','P','Gray; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The cat has a uniform blue-gray coat with short, very dense fur. It has a broad round face, small upright ears and amber-colored eyes. The body is stocky, with thick legs and a rounded outline.','images/items/CAT-02-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-03-01','CAT-03','80.00','48.00','1','P','Gray; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The cat has a gray coat with a slightly warm cast and short, dense fur. Its ears are upright and triangular. It has a broad muzzle, yellow-green eyes and a thick tail with subtle darker shading near the tip.','images/items/CAT-03-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-03-02','CAT-03','80.00','48.00','1','P','Cream / Gray; other',NULL,NULL,NULL,NULL,'OTHER','UNKNOWN','The cat has pale cream fur with darker gray coloring on the face and ears. Longer soft hair frames the cheeks and neck. It has upright triangular ears, a gray nose and bright blue eyes.','images/items/CAT-03-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-04-01','CAT-04','80.00','48.00','1','P','White; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The cat has very long, fluffy white fur with a full chest ruff and a heavily plumed tail. Its face is broad and flattened, with a very short muzzle. Small upright ears emerge from the long hair, and the eyes and nose are dark.','images/items/CAT-04-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-04-02','CAT-04','80.00','48.00','1','P','Brown / Black / White; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The cat has long brown and black tabby fur with a white chest, lower face and visible paws. Dark stripes mark the forehead and cheeks. Its face is broad and short-muzzled, with long hair surrounding the ears and cheeks.','images/items/CAT-04-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-04-03','CAT-04','80.00','48.00','1','P','Gray; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The cat has a thick gray coat with long fur around the cheeks, chest and tail. Its face is broad and flattened, with a short muzzle and small upright ears. The eyes are amber, and the legs are densely furred.','images/items/CAT-04-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-05-01','CAT-05','80.00','48.00','1','P','Cream / Brown; other',NULL,NULL,NULL,NULL,'OTHER','UNKNOWN','The cat has cream body fur with a dark brown face, ears and legs. The coat is soft and relatively long around the neck and chest. It has upright triangular ears, blue eyes and a dark nose.','images/items/CAT-05-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-05-02','CAT-05','80.00','48.00','1','P','Cream / Brown; other',NULL,NULL,NULL,NULL,'OTHER','UNKNOWN','The cat has a short cream-brown coat with much darker brown coloring on the face, ears and legs. Its ears are large, upright and triangular. It has blue eyes, a dark nose and a slender tapered muzzle.','images/items/CAT-05-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-05-03','CAT-05','80.00','48.00','1','P','Cream / Gray; other',NULL,NULL,NULL,NULL,'OTHER','UNKNOWN','The cat has a short pale cream-gray coat with darker gray fur on the face, ears and legs. Its upright ears are large and triangular. It has pale blue eyes and a narrow muzzle with a dark gray nose.','images/items/CAT-05-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-06-01','CAT-06','80.00','48.00','1','P','White / Gray; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The cat has long, soft white fur with gray areas beside the eyes and on the upper head. A broad white central blaze continues over the muzzle. The visible eye is blue, the nose is pink, and long fine hair frames the cheek.','images/items/CAT-06-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-06-02','CAT-06','80.00','48.00','1','P','White / Brown / Cream; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The cat has long cream-white fur with brown areas on the ears, around the eyes and on the bushy tail. A white blaze runs down the face, and the chest and paws are white. It has blue eyes, a pink nose and a full neck ruff.','images/items/CAT-06-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-06-03','CAT-06','80.00','48.00','1','P','White / Cream / Orange; other',NULL,NULL,NULL,NULL,'OTHER','UNKNOWN','The cat has a long white and cream coat with pale orange coloring around the ears and eyes. Its chest carries a full soft ruff. It has blue eyes, a pink nose and upright ears with long inner hairs.','images/items/CAT-06-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-07-01','CAT-07','80.00','48.00','1','P','Brown / Black / Cream; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The cat has brown tabby fur with dark stripes on the forehead and cheeks and lighter cream hair on the muzzle and chest. A long ruff frames the neck. It has pointed ears with tufts, long whiskers and a broad muzzle.','images/items/CAT-07-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-07-02','CAT-07','80.00','48.00','1','P','Black / Gray; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The cat has a long dark gray coat with black tabby stripes on the face and front legs. A thick ruff surrounds the chest and cheeks. Its ears are tall with prominent tufts, and its eyes are yellow-green.','images/items/CAT-07-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-07-03','CAT-07','80.00','48.00','1','P','Silver / Gray / Black; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The cat has long silver-gray fur with dark stripes on the forehead, cheeks and legs. The neck and chest have a full pale ruff. Its ears are tall and tufted, and the muzzle is broad with long whiskers.','images/items/CAT-07-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-08-01','CAT-08','80.00','48.00','1','P','Brown / Black; spotted',NULL,NULL,NULL,NULL,'SPOTTED','UNKNOWN','The cat has short brown fur with dark spots and irregular dark markings across the body. Narrow black stripes mark the forehead and cheeks. The muzzle is lighter, the ears are upright, and the eyes are golden.','images/items/CAT-08-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-08-02','CAT-08','80.00','48.00','1','P','Brown / Black / Cream; spotted',NULL,NULL,NULL,NULL,'SPOTTED','UNKNOWN','The cat has a short brown coat with large dark spots and rosette-like markings along the sides. Dark stripes cross the face, legs and tail. The lower muzzle is pale cream, and the body has a lean outline with a long tail.','images/items/CAT-08-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('CAT-08-03','CAT-08','80.00','48.00','1','P','Tan / Brown / Black; spotted',NULL,NULL,NULL,NULL,'SPOTTED','UNKNOWN','The cat has a short warm tan coat with dark brown spots and elongated rosettes on the back and sides. Dark stripes mark the legs and face. Its ears are upright, and the tail is long with darker bands.','images/items/CAT-08-03.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-01-01','SMP-01','30.00','18.00','1','P','Black / White / Brown; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The hamster has a dark head with a narrow white blaze and a broad white band across the shoulders and body. Brown shading is visible around the small rounded ears. It has long whiskers, dark eyes and a pink nose.','images/items/SMP-01-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-01-02','SMP-01','30.00','18.00','1','P','Cream / White; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The hamster has soft cream fur over the head and back with a broad lighter white band across the body. Its ears are small and rounded. The face has a short muzzle, fine whiskers and a pink nose.','images/items/SMP-01-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-04-01','SMP-04','30.00','18.00','1','P','Tan; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The guinea pig has an even tan coat with long, straight hair lying along the body. It has a rounded body outline, small rounded ears and a blunt muzzle. The eye is dark, and no distinct coat patches are visible.','images/items/SMP-04-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-04-02','SMP-04','30.00','18.00','1','P','White / Black / Tan; tricolor',NULL,NULL,NULL,NULL,'TRICOLOR','UNKNOWN','The selected guinea pig has short white fur with black and tan patches around the head and front shoulders. A white stripe runs along the center of the face. It has small rounded ears, a blunt muzzle and a compact body.','images/items/SMP-04-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-06-01','SMP-06','30.00','18.00','1','P','Orange / Tan; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The rabbit has a short, dense orange-tan coat with slightly lighter fur around the lower muzzle. Its ears are short, upright and rounded at the tips. The body is compact and rounded, with a short muzzle and dark eyes.','images/products/SMP-06.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('SMP-08-01','SMP-08','30.00','18.00','1','P','Brown / Cream; mottled',NULL,NULL,NULL,NULL,'MOTTLED','UNKNOWN','The hedgehog has densely packed spines with alternating brown and cream sections, creating a mottled appearance across the back. The face and underside have pale fine fur. It has a long pointed muzzle, small ears and a dark nose.','images/products/SMP-08.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-01-01','FSH-01','15.00','9.00','1','P','Orange / Silver; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The fish has a bright orange back and upper sides with a silvery lower head and belly. Large overlapping scales are clearly visible. The body is deep and oval, with a single forked tail and partly translucent gray fins.','images/items/FSH-01-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-01-02','FSH-01','15.00','9.00','1','P','Gold / Silver; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The fish has a golden upper body and pale silvery lower sides with large, clearly outlined scales. Its body is deep and laterally flattened. The fins are translucent with light warm shading, and the tail is forked.','images/items/FSH-01-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-02-01','FSH-02','15.00','9.00','1','P','Blue / Green / Yellow / Black; spotted',NULL,NULL,NULL,NULL,'SPOTTED','UNKNOWN','The fish has an iridescent blue-green body with dark spots and short irregular markings. Its broad fan-shaped tail has a pale yellow-blue ground with dense dark markings. The dorsal fin is extended and patterned, while the body is slender.','images/items/FSH-02-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-02-02','FSH-02','15.00','9.00','1','P','Blue / Yellow / Orange / Black; spotted',NULL,NULL,NULL,NULL,'SPOTTED','UNKNOWN','The selected fish has a slender iridescent blue body with orange-yellow patches and distinct black spots along the lower side. Its tail has dark rays with yellow areas near the edges. The dorsal fin is fine and translucent.','images/items/FSH-02-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-03-01','FSH-03','15.00','9.00','1','P','Blue / Red; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The fish has a vivid blue scaled body with broad flowing blue fins. Dark rays radiate through the fan-shaped tail and extended lower fin. Small red areas are visible on the narrow fins beneath the head.','images/items/FSH-03-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-03-02','FSH-03','15.00','9.00','1','P','Cream / Blue / Red; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The fish has a pale cream-pink body with long blue fins containing red streaks. The fin rays project beyond the membrane, producing a spiky fringed outline. The tail and lower fins are elongated, and the eyes are dark.','images/items/FSH-03-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-04-01','FSH-04','15.00','9.00','1','P','Blue / Red / Silver; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The selected fish has a silvery body with an iridescent blue stripe along the side and a red band restricted to the rear lower half. The front underside is pale silver. Its fins are small and translucent, and the tail is forked.','images/items/FSH-04-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-04-02','FSH-04','15.00','9.00','1','P','Blue / Red / Silver; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The selected fish has a narrow silvery body with a bright blue horizontal stripe and red coloring along the rear lower side. Its fins are small and translucent. The tail is forked, and the eye is dark.','images/items/FSH-04-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-05-01','FSH-05','15.00','9.00','1','P','Silver / Black / Gold; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The selected fish has a tall silvery body with irregular dark patches and a pale golden area on the upper head. Its dorsal and lower fins are tall and pointed. Two very long thread-like pelvic fins extend beneath the body.','images/items/FSH-05-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-05-02','FSH-05','15.00','9.00','1','P','Gold / Silver; bicolor',NULL,NULL,NULL,NULL,'BICOLOR','UNKNOWN','The fish has a tall, flattened body with a golden upper region and silvery lower sides. The dorsal and lower fins form long triangular points with fine visible rays. Two thread-like pelvic fins extend far below the body.','images/items/FSH-05-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-06-01','FSH-06','15.00','9.00','1','P','Orange / Yellow; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The fish has a nearly circular, laterally flattened body with bright orange and yellow coloration. Broad dorsal and lower fins follow the rounded body outline and have fine darker rays. The eye is red, and narrow pelvic fins extend beneath the head.','images/items/FSH-06-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-06-02','FSH-06','15.00','9.00','1','P','Yellow / Brown / Blue; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The fish has a round yellow-brown body crossed by several dark vertical bands. Turquoise-blue wavy lines cover the face and edges of the dorsal and lower fins. The body is strongly flattened from side to side.','images/items/FSH-06-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-07-01','FSH-07','15.00','9.00','1','P','Orange / Black; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The selected fish has an orange body with dark markings near the base of the tail and on parts of the fins. Its body is short and deep, with a small dorsal fin and a fan-shaped tail. The eye is dark, and the outer fin edges are translucent.','images/items/FSH-07-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-07-02','FSH-07','15.00','9.00','1','P','Yellow; solid',NULL,NULL,NULL,NULL,'SOLID','UNKNOWN','The fish has a bright yellow body with a slightly paler underside and clearly outlined scales. Its body is short and deep, with a rounded belly. The tail is fan-shaped, and the fins are translucent yellow with fine darker rays.','images/items/FSH-07-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('FSH-08-02','FSH-08','15.00','9.00','1','P','Silver / Black; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The fish has a pale silvery body with a dark horizontal stripe running from behind the eye toward the tail. Small dark markings are visible along the back. It has short barbels around the downward-facing mouth and translucent fins.','images/items/FSH-08-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-01-01','BRD-01','40.00','24.00','1','P','Green / Yellow / Black / Blue; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The bird has green body feathers and a yellow head with fine black barring. Black and yellow scalloped markings cover the wings. The tail is long and tapered with blue-green feathers, and the bill is short and curved.','images/items/BRD-01-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-02-01','BRD-02','40.00','24.00','1','P','Gray / White / Yellow / Orange; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The bird has gray body feathers with large white wing areas. Its face and upright crest are yellow, with a round orange cheek patch. The tail is long and tapered, and the bill is short and curved.','images/items/BRD-02-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-02-02','BRD-02','40.00','24.00','1','P','Gray / White / Yellow / Orange; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The bird has a gray body with white wing panels, a pale yellow face and an orange cheek patch. A narrow pointed crest rises from the head. Its long tail has visible pale barring along the underside.','images/items/BRD-02-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-03-01','BRD-03','40.00','24.00','1','P','Green / Yellow / Orange; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The bird has green wings and body feathers, a yellow upper chest and an orange face. A pale ring surrounds the dark eye. The beak is short, thick and red, and the tail is short and tapered.','images/items/BRD-03-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-03-02','BRD-03','40.00','24.00','1','P','Green / Yellow / Orange; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The bird has green plumage with a yellow neck and orange face. Darker green feathers define the folded wings. It has a pale eye ring, a thick red hooked beak and a short tail.','images/items/BRD-03-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-04-01','BRD-04','40.00','24.00','1','P','Brown / Yellow / Cream; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The bird has brown upper feathers with darker streaks and pale cream-yellow areas on the chest and belly. The wings have dark feathers edged with lighter color. It has a short conical bill and a narrow tail.','images/items/BRD-04-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-05-01','BRD-05','40.00','24.00','1','P','Gray / Black / White / Brown; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The bird has smooth gray upper plumage, a black cap and large white cheek patches. The lower belly is pale brown, and the tail is dark. It has a thick pink-red conical bill and pink legs.','images/items/BRD-05-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-05-02','BRD-05','40.00','24.00','1','P','Gray / Black / White / Brown; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The bird has a gray chest and back, a pale brown belly and a black head with white cheek patches. Its bill is thick, conical and pink-red. A reddish eye ring surrounds the dark eye, and the legs are pink.','images/items/BRD-05-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('BRD-06-01','BRD-06','40.00','24.00','1','P','Gray / White / Black / Orange / Brown; striped',NULL,NULL,NULL,NULL,'STRIPED','UNKNOWN','The bird has gray upper plumage, an orange cheek patch and fine black-and-white barring across the throat. A dark band crosses the upper chest. Brown side patches contain small white spots, and the bill is orange-red.','images/items/BRD-06-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-01-01','RPT-01','50.00','30.00','1','P','Unknown; mottled',NULL,NULL,NULL,NULL,'MOTTLED','UNKNOWN','The gecko has irregular dark mottling and streaks over a lighter ground color. The skin has a fine granular texture, and the head is broad with a large round eye. The visible limbs are short and sturdy.','images/items/RPT-01-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-01-02','RPT-01','50.00','30.00','1','P','Yellow / Cream / Brown; spotted',NULL,NULL,NULL,NULL,'SPOTTED','UNKNOWN','The gecko has pale yellow and cream skin covered with large brown spots and irregular blotches. The head is broad with prominent eyes. The body has a bumpy texture, and the limbs are short with slender toes.','images/items/RPT-01-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-02-01','RPT-02','50.00','30.00','1','P','Yellow / Cream; mottled',NULL,NULL,NULL,NULL,'MOTTLED','UNKNOWN','The gecko has yellow skin with pale cream mottling along the back and sides. Raised crests extend above the eyes and along the upper body. It has a broad head, large eyes, spread toes and a long tapering tail.','images/items/RPT-02-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-03-01','RPT-03','50.00','30.00','1','P','Gray / Brown / Orange; mottled',NULL,NULL,NULL,NULL,'MOTTLED','UNKNOWN','The lizard has rough gray-brown scales with orange shading around the head. A dark spiny beard lies beneath the jaw, and rows of pointed scales edge the sides of the body. The head is broad and triangular, with sturdy limbs.','images/items/RPT-03-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-03-02','RPT-03','50.00','30.00','1','P','Gray / Orange / Yellow; mottled',NULL,NULL,NULL,NULL,'MOTTLED','UNKNOWN','The lizard has orange-yellow scales around the eye and upper head, with darker gray scales beneath the jaw. The throat carries dense pointed spines. Its head is broad and wedge-shaped, and the visible skin has a rough granular texture.','images/items/RPT-03-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-04-01','RPT-04','50.00','30.00','1','P','Orange / Black / Cream; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The snake has an orange upper head and visible body sections with dark-edged markings. The lower jaw is cream with distinct black bars. Its head is narrow, with a rounded snout and smooth-looking scales.','images/items/RPT-04-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-04-02','RPT-04','50.00','30.00','1','P','Brown / Gray / Yellow; mottled',NULL,NULL,NULL,NULL,'MOTTLED','UNKNOWN','The snake has a gray-brown body with darker irregular markings and yellow shading along the lower side. Small dark markings cross the pale lower jaw. The head is narrow and elongated, and the scales have a fine overlapping pattern.','images/items/RPT-04-02.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-05-01','RPT-05','50.00','30.00','1','P','Unknown; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The snake has a dark ground pattern with large pale oval and irregular loop-shaped patches along the body. Fine overlapping scales cover the thick body. The head is distinct from the neck, with pale lines along its sides.','images/items/RPT-05-01.jpg');
INSERT INTO ITEM (ITEMID,PRODUCTID,LISTPRICE,UNITCOST,SUPPLIER,STATUS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5,PATTERN,ESTIMATED_AGE_STAGE,DETAIL_DESCRIPTION,IMAGE_PATH) VALUES ('RPT-06-01','RPT-06','50.00','30.00','1','P','Yellow / Brown; patched',NULL,NULL,NULL,NULL,'PATCHED','UNKNOWN','The tortoise has a domed yellow-brown shell with large dark patches centered on the scutes. The head and legs have coarse yellow-brown scales with darker markings. Its front limbs are thick, with visible claws.','images/products/RPT-06.jpg');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-01-01','GOLD');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-01-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-01-02','GOLD');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-01-03','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-01-04','GOLD');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-01-04','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-02-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-02-02','GOLD');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-02-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-02-03','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-02-03','GOLD');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-02-04','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-03','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-03','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-04','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-04','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-03-05','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-04-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-04-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-02','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-03','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-03','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-04','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-05-04','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-06-01','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-06-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-06-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-06-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-06-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-06-03','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-06-03','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-07-01','RED');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-07-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-07-02','RED');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-07-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-07-03','RED');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-07-03','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-01','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-02','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-03','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-03','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-04','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-08-04','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-09-01','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-09-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-09-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-09-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-10-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-10-01','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-10-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-10-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-10-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-11-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-11-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-11-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-11-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-11-03','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-11-03','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-11-03','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-12-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-12-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-12-03','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-12-03','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-13-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-13-01','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-13-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-13-02','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-13-03','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-13-03','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-14-01','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-14-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-14-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-14-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-14-02','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-14-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-15-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('DOG-15-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-01-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-01-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-02-01','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-02-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-03-01','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-03-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-03-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-04-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-04-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-04-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-04-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-04-03','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-05-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-05-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-05-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-05-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-05-03','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-05-03','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-06-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-06-01','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-06-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-06-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-06-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-06-03','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-06-03','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-06-03','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-07-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-07-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-07-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-07-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-07-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-07-03','SILVER');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-07-03','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-07-03','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-08-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-08-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-08-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-08-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-08-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-08-03','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-08-03','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('CAT-08-03','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-01-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-01-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-01-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-01-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-01-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-04-01','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-04-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-04-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-04-02','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-06-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-06-01','TAN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-08-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('SMP-08-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-01-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-01-01','SILVER');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-01-02','GOLD');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-01-02','SILVER');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-02-01','BLUE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-02-01','GREEN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-02-01','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-02-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-02-02','BLUE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-02-02','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-02-02','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-02-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-03-01','BLUE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-03-01','RED');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-03-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-03-02','BLUE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-03-02','RED');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-04-01','BLUE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-04-01','RED');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-04-01','SILVER');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-04-02','BLUE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-04-02','RED');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-04-02','SILVER');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-05-01','SILVER');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-05-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-05-01','GOLD');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-05-02','GOLD');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-05-02','SILVER');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-06-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-06-01','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-06-02','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-06-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-06-02','BLUE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-07-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-07-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-07-02','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-08-02','SILVER');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('FSH-08-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-01-01','GREEN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-01-01','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-01-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-01-01','BLUE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-02-01','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-02-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-02-01','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-02-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-02-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-02-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-02-02','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-02-02','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-03-01','GREEN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-03-01','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-03-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-03-02','GREEN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-03-02','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-03-02','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-04-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-04-01','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-04-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-05-01','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-05-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-05-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-05-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-05-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-05-02','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-05-02','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-05-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-06-01','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-06-01','WHITE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-06-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-06-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('BRD-06-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-01-01','UNKNOWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-01-02','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-01-02','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-01-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-02-01','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-02-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-03-01','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-03-01','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-03-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-03-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-03-02','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-03-02','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-04-01','ORANGE');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-04-01','BLACK');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-04-01','CREAM');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-04-02','BROWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-04-02','GRAY');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-04-02','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-05-01','UNKNOWN');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-06-01','YELLOW');
INSERT INTO ITEM_COLOR (ITEMID,COLOR) VALUES ('RPT-06-01','BROWN');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-01-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-01-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-01-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-01-04','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-02-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-02-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-02-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-02-04','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-03-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-03-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-03-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-03-04','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-03-05','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-04-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-04-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-05-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-05-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-05-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-05-04','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-06-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-06-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-06-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-07-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-07-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-07-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-08-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-08-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-08-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-08-04','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-09-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-09-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-10-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-10-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-11-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-11-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-11-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-12-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-12-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-12-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-13-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-13-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-13-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-14-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-14-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('DOG-15-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-01-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-02-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-02-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-03-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-03-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-04-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-04-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-04-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-05-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-05-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-05-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-06-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-06-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-06-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-07-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-07-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-07-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-08-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-08-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('CAT-08-03','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('SMP-01-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('SMP-01-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('SMP-04-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('SMP-04-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('SMP-06-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('SMP-08-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-01-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-01-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-02-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-02-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-03-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-03-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-04-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-04-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-05-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-05-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-06-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-06-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-07-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-07-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('FSH-08-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-01-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-02-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-02-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-03-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-03-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-04-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-05-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-05-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('BRD-06-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-01-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-01-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-02-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-03-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-03-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-04-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-04-02','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-05-01','1');
INSERT INTO INVENTORY (ITEMID,QTY) VALUES ('RPT-06-01','1');
