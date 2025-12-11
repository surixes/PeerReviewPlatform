class LikeService:
    def __init__(self):
self.data = {}

    def like(self, user, post):
self.data.setdefault(post, set()).add(user)

    def count(self, post):
return len(self.data.get(post, []))

s = LikeService()
s.like("anna", 1)
s.like("pavel", 1)
print(s.count(1))
