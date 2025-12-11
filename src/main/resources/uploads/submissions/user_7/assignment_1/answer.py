class Node:
    def __init__(self, v):
        self.v = v
        self.next = None

def print_list(n):
    cur = n
    while cur:
        print(cur.v, end=" -> ")
        cur = cur.next
    print("None")

a = Node(1)
a.next = Node(2)
a.next.next = Node(3)

print_list(a)
