package com.example.intelliclass

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseExpandableListAdapter
import android.widget.TextView

class ResultsExpandableAdapter(
    private val ctx: Context,
    private val groupList: List<String>,
    private val childMap: Map<String, List<StudentResultsActivity.SubjectRow>>
) : BaseExpandableListAdapter() {

    override fun getGroupCount(): Int = groupList.size
    override fun getChildrenCount(groupPosition: Int): Int =
        childMap[groupList[groupPosition]]?.size ?: 0

    override fun getGroup(groupPosition: Int): Any = groupList[groupPosition]
    override fun getChild(groupPosition: Int, childPosition: Int): Any =
        childMap[groupList[groupPosition]]?.get(childPosition)
            ?: StudentResultsActivity.SubjectRow("", "N/A")

    override fun getGroupId(groupPosition: Int): Long = groupPosition.toLong()
    override fun getChildId(groupPosition: Int, childPosition: Int): Long = childPosition.toLong()
    override fun hasStableIds(): Boolean = false

    override fun getGroupView(groupPosition: Int, isExpanded: Boolean, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(ctx).inflate(R.layout.list_group_exam, parent, false)
        val tv = view.findViewById<TextView>(R.id.tvExamName)
        tv.text = groupList[groupPosition]
        return view
    }

    override fun getChildView(groupPosition: Int, childPosition: Int, isLastChild: Boolean, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(ctx).inflate(R.layout.list_item_subject, parent, false)
        val item = (getChild(groupPosition, childPosition) as StudentResultsActivity.SubjectRow)
        view.findViewById<TextView>(R.id.tvSubjectName).text = item.name
        view.findViewById<TextView>(R.id.tvMarks).text = item.displayMarks
        return view
    }

    override fun isChildSelectable(groupPosition: Int, childPosition: Int): Boolean = false
}
