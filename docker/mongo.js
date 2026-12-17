db.getSiblingDB('birdwatching').subscription.createIndex({userId: 1, birdId: 1}, {unique: true});
db.getSiblingDB('birdwatching').subscription.createIndex({birdId: 1, createdAt: 1});
db.getSiblingDB('birdwatching').notifications.createIndex({userId: 1, createdAt: -1});
