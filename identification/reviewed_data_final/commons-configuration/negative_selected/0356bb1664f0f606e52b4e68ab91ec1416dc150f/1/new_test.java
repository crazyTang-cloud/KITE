    public void testGetParentForRoot()
    {
        TreeData treeData = createTreeData(ROOT_AUTHORS_TREE);
        assertNull("Got a parent", treeData.getParent(ROOT_AUTHORS_TREE));
    }