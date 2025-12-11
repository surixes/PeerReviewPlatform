#include <vector>
#include <iostream>
using namespace std;

vector<int> selSort(vector<int> a)
{
    for (int i = 0; i < a.size(); i++)
    {
        int m = i;
        for (int j = i + 1; j < a.size(); j++)
        {
            if (a[j] < a[m])
                m = j;
        }
        swap(a[i], a[m]);
    }
    return a;
}

int main()
{
    auto v = selSort({4, 3, 9, 1, 0});
    for (int x : v)
        cout << x << " ";
}
